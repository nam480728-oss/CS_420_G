// Server GIẢ để test App/Web khi chưa nối được back-end Java. Trả JSON giống docs/mock/.
// Dữ liệu nằm trong RAM, tắt là mất. Không dùng thay back-end của đồ án.
const fs = require('fs');
const http = require('http');
const path = require('path');
const { WebSocketServer } = require('ws');

const PORT = Number(process.env.PORT) || 8080;
const WEB_DIR = path.resolve(__dirname, '../../web');
const seed = (name) => require(`../src/services/mock/${name}.json`).data;

const menu = seed('menu-items');
const tables = seed('tables').map((t) => ({ ...t, status: 'AVAILABLE', currentOrder: null }));
const orders = [];
let nextItemId = 1;

class ApiError extends Error {
  constructor(status, code, message) {
    super(message);
    Object.assign(this, { status, code });
  }
}
const invalid = (why) => new ApiError(400, 'VALIDATION_ERROR', `Dữ liệu không hợp lệ: ${why}`);
const notFound = (what) => new ApiError(404, 'NOT_FOUND', `Không tìm thấy ${what}`);
const now = () => new Date(Date.now() + 7 * 3600 * 1000).toISOString().slice(0, 19);

// ---------- WebSocket STOMP (chỉ đủ cho CONNECT, SUBSCRIBE, MESSAGE) ----------
const subscriptions = new Map(); // socket -> Map(id -> topic)
let messageId = 0;

function publish(topic, type, data) {
  const body = JSON.stringify({ type, timestamp: now(), data });
  for (const [socket, subs] of subscriptions) {
    for (const [id, destination] of subs) {
      if (destination !== topic) continue;
      socket.send(
        `MESSAGE\ndestination:${topic}\nsubscription:${id}\nmessage-id:${++messageId}\n` +
          `content-type:application/json\n\n${body}\0`
      );
    }
  }
  console.log(`[WS] ${topic} ${type}`);
}

function onFrame(socket, frame) {
  const [command, ...lines] = frame.replace(/\r/g, '').split('\n\n')[0].split('\n');
  const headers = Object.fromEntries(
    lines.map((l) => [l.slice(0, l.indexOf(':')), l.slice(l.indexOf(':') + 1)])
  );
  if (command === 'CONNECT' || command === 'STOMP') {
    socket.send('CONNECTED\nversion:1.2\nheart-beat:0,0\n\n\0');
  } else if (command === 'SUBSCRIBE') {
    subscriptions.get(socket).set(headers.id, headers.destination);
  } else if (command === 'UNSUBSCRIBE') {
    subscriptions.get(socket).delete(headers.id);
  } else if (command === 'DISCONNECT' && headers.receipt) {
    socket.send(`RECEIPT\nreceipt-id:${headers.receipt}\n\n\0`);
  }
}

// ---------- Nghiệp vụ ----------
const tableRef = ({ id, code, name }) => ({ id, code, name });

function checkItems(items) {
  if (!Array.isArray(items) || items.length < 1 || items.length > 30) {
    throw invalid('items phải có từ 1 đến 30 phần tử');
  }
  return items.map((line) => {
    const quantity = line?.quantity;
    if (!Number.isInteger(line?.menuItemId)) throw invalid('menuItemId bắt buộc');
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > 50) {
      throw invalid('quantity phải từ 1 đến 50');
    }
    const note = String(line.note ?? '');
    if (note.length > 255) throw invalid('note tối đa 255 ký tự');
    return { menuItemId: line.menuItemId, quantity, note };
  });
}

function findItems(lines) {
  return lines.map((line) => {
    const item = menu.find((m) => m.id === line.menuItemId);
    if (!item) throw notFound(`món ${line.menuItemId}`);
    if (!item.available) {
      throw new ApiError(400, 'MENU_ITEM_UNAVAILABLE', `Món ${item.name} đã hết`);
    }
    return { ...line, item };
  });
}

function addLines(order, lines) {
  for (const { item, quantity, note } of lines) {
    order.items.push({
      id: nextItemId++, menuItemId: item.id, itemName: item.name, unitPrice: item.price,
      quantity, lineTotal: item.price * quantity, note, createdAt: now(),
    });
  }
  order.itemCount = order.items.reduce((sum, i) => sum + i.quantity, 0);
  order.total = order.items.reduce((sum, i) => sum + i.lineTotal, 0);
  const { id, orderCode, itemCount, total, createdAt } = order;
  Object.assign(tables.find((t) => t.id === order.table.id), {
    status: 'OCCUPIED',
    currentOrder: { id, orderCode, itemCount, total, createdAt },
  });
}

function findOrder(id) {
  const order = orders.find((o) => o.id === Number(id));
  if (!order) throw notFound(`order ${id}`);
  return order;
}

function createOrder(body) {
  const waiterName = String(body.waiterName ?? '').trim();
  const note = String(body.note ?? '');
  if (!Number.isInteger(body.tableId)) throw invalid('tableId bắt buộc');
  if (!waiterName || waiterName.length > 50) throw invalid('waiterName từ 1 đến 50 ký tự');
  if (note.length > 255) throw invalid('note tối đa 255 ký tự');
  const checked = checkItems(body.items);

  const table = tables.find((t) => t.id === body.tableId);
  if (!table) throw notFound(`bàn ${body.tableId}`);
  if (table.status !== 'AVAILABLE') {
    throw new ApiError(409, 'TABLE_OCCUPIED', `${table.name} đang có khách`);
  }
  const lines = findItems(checked);

  const id = orders.length + 1;
  const order = {
    id, orderCode: `OD-${String(id).padStart(4, '0')}`, status: 'OPEN', table: tableRef(table),
    waiterName, note, items: [], itemCount: 0, total: 0, paymentMethod: null,
    createdAt: now(), paidAt: null,
  };
  addLines(order, lines);
  orders.push(order);
  publish('/topic/orders', 'ORDER_CREATED', order);
  publish('/topic/tables', 'TABLE_STATUS_CHANGED', { tableId: table.id, status: 'OCCUPIED' });
  return order;
}

function addItems(id, body) {
  const checked = checkItems(body.items);
  const order = findOrder(id);
  if (order.status !== 'OPEN') {
    throw new ApiError(409, 'ORDER_NOT_OPEN', `Order ${order.orderCode} đã đóng`);
  }
  addLines(order, findItems(checked));
  publish('/topic/orders', 'ORDER_ITEMS_ADDED', order);
  return order;
}

function pay(id, body) {
  if (!['CASH', 'TRANSFER'].includes(body.paymentMethod)) {
    throw invalid('paymentMethod phải là CASH hoặc TRANSFER');
  }
  const order = findOrder(id);
  if (order.status === 'PAID') {
    throw new ApiError(409, 'ORDER_ALREADY_PAID', `Order ${order.orderCode} đã được thanh toán`);
  }
  Object.assign(order, { status: 'PAID', paymentMethod: body.paymentMethod, paidAt: now() });
  Object.assign(tables.find((t) => t.id === order.table.id), {
    status: 'AVAILABLE',
    currentOrder: null,
  });
  publish('/topic/orders', 'ORDER_PAID', order);
  publish('/topic/tables', 'TABLE_STATUS_CHANGED', { tableId: order.table.id, status: 'AVAILABLE' });
  return order;
}

// ---------- REST ----------
function route(method, url, body) {
  const p = url.pathname.replace('/api/v1', '');
  let m;
  if (method === 'GET') {
    if (p === '/health') return [200, { status: 'UP', serverTime: now() }];
    if (p === '/tables') return [200, tables];
    if (p === '/menu-items') return [200, menu];
    if (p === '/orders') {
      const status = url.searchParams.get('status');
      if (status && !['OPEN', 'PAID'].includes(status)) throw invalid('status không hợp lệ');
      return [200, orders.filter((o) => !status || o.status === status)];
    }
    if ((m = p.match(/^\/orders\/(\d+)$/))) return [200, findOrder(m[1])];
  }
  if (method === 'POST') {
    if (p === '/orders') {
      const order = createOrder(body);
      return [201, order, `Đã mở order ${order.orderCode} cho ${order.table.name}`];
    }
    if ((m = p.match(/^\/orders\/(\d+)\/items$/))) return [200, addItems(m[1], body)];
    if ((m = p.match(/^\/orders\/(\d+)\/pay$/))) return [200, pay(m[1], body)];
  }
  throw notFound(url.pathname);
}

function send(res, status, payload) {
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8' });
  res.end(JSON.stringify(payload));
}

const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.svg': 'image/svg+xml' };

// Phục vụ luôn Web Thu ngân (thư mục web/) như back-end thật
function serveWeb(pathname, res) {
  const file = path.join(WEB_DIR, pathname === '/' ? 'index.html' : pathname);
  if (!file.startsWith(WEB_DIR + path.sep)) return res.writeHead(404).end();
  fs.readFile(file, (error, data) => {
    if (error) return res.writeHead(404).end('Not found');
    res.writeHead(200, { 'Content-Type': `${TYPES[path.extname(file)] || 'application/octet-stream'}; charset=utf-8` });
    res.end(data);
  });
}

const server = http.createServer((req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') return res.writeHead(204).end();

  const url = new URL(req.url, 'http://localhost');
  if (!url.pathname.startsWith('/api/')) return serveWeb(url.pathname, res);

  let raw = '';
  req.setEncoding('utf8');
  req.on('data', (chunk) => {
    raw += chunk;
    if (raw.length > 100000) req.destroy();
  });
  req.on('end', () => {
    try {
      let body = {};
      if (req.method === 'POST') {
        try {
          body = JSON.parse(raw) || {};
        } catch {
          throw invalid('JSON hỏng');
        }
      }
      const [status, data, message = 'OK'] = route(req.method, url, body);
      send(res, status, { success: true, message, errorCode: null, data });
    } catch (e) {
      const known = e instanceof ApiError;
      if (!known) console.error(e);
      send(res, known ? e.status : 500, {
        success: false,
        message: known ? e.message : 'Lỗi hệ thống, vui lòng thử lại',
        errorCode: known ? e.code : 'INTERNAL_ERROR',
        data: null,
      });
    }
    console.log(`${req.method} ${req.url} ${res.statusCode}`);
  });
});

new WebSocketServer({ server, path: '/ws' }).on('connection', (socket) => {
  subscriptions.set(socket, new Map());
  socket.on('message', (data) => {
    data.toString().split('\0').forEach((frame) => {
      const text = frame.replace(/^[\r\n]+/, '');
      if (text) onFrame(socket, text);
    });
  });
  socket.on('close', () => subscriptions.delete(socket));
});

server.listen(PORT, '0.0.0.0', () => console.log(`Mock server: http://localhost:${PORT}`));
