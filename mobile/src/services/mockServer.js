// Server giả trong bộ nhớ cho USE_MOCK = true. Tắt app là trở về dữ liệu mẫu.
const copy = (value) => JSON.parse(JSON.stringify(value));

const tables = copy(require('./mock/tables.json').data);
const menu = require('./mock/menu-items.json').data;
const orders = copy(require('./mock/orders-open.json').data);

const fail = (code, message) => Promise.reject({ code, message });
const now = () => new Date(Date.now() + 7 * 3600 * 1000).toISOString().slice(0, 19);
const findOrder = (id) => orders.find((o) => o.id === id);

function addLines(order, items) {
  let nextId = Math.max(0, ...orders.flatMap((o) => o.items.map((i) => i.id)));
  items.forEach(({ menuItemId, quantity, note }) => {
    const item = menu.find((m) => m.id === menuItemId);
    order.items.push({
      id: ++nextId, menuItemId, itemName: item.name, unitPrice: item.price,
      quantity, lineTotal: item.price * quantity, note: note || '', createdAt: now(),
    });
  });
  order.itemCount = order.items.reduce((sum, i) => sum + i.quantity, 0);
  order.total = order.items.reduce((sum, i) => sum + i.lineTotal, 0);
  const table = tables.find((t) => t.id === order.table.id);
  table.status = 'OCCUPIED';
  table.currentOrder = {
    id: order.id, orderCode: order.orderCode, itemCount: order.itemCount,
    total: order.total, createdAt: order.createdAt,
  };
}

export const getTables = () => Promise.resolve(copy(tables));
export const getMenuItems = () => Promise.resolve(copy(menu));

export const getOrder = (id) => {
  const order = findOrder(id);
  return order ? Promise.resolve(copy(order)) : fail('NOT_FOUND', `Không tìm thấy order ${id}`);
};

export const createOrder = ({ tableId, waiterName, note, items }) => {
  const table = tables.find((t) => t.id === tableId);
  if (table.status === 'OCCUPIED') return fail('TABLE_OCCUPIED', `${table.name} đang có khách`);
  const id = Math.max(0, ...orders.map((o) => o.id)) + 1;
  const order = {
    id, orderCode: `OD-${String(id).padStart(4, '0')}`, status: 'OPEN',
    table: { id: table.id, code: table.code, name: table.name },
    waiterName, note: note || '', items: [], paymentMethod: null, createdAt: now(), paidAt: null,
  };
  orders.push(order);
  addLines(order, items);
  return Promise.resolve(copy(order));
};

export const addItems = (orderId, items) => {
  const order = findOrder(orderId);
  if (!order) return fail('NOT_FOUND', `Không tìm thấy order ${orderId}`);
  addLines(order, items);
  return Promise.resolve(copy(order));
};
