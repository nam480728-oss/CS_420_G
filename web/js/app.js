/**
 * Bộ điều khiển chính Web Thu ngân (WEB-01 -> WEB-06).
 */
(() => {
  const state = {
    tables: [],
    openOrders: [],
    selectedTableId: null,
    selectedOrder: null,
    selectedArea: "ALL",
    paymentMethod: "CASH",
    isPaying: false,
    soundEnabled: true,
    logFilter: "ALL",
    logs: [],
    flashedTableIds: new Set(),
    recentlyPaidOrderIds: new Set(),
  };

  // Chống dữ liệu cũ ghi đè dữ liệu mới khi REST và WebSocket chạy song song
  let loadSeq = 0;
  let selectSeq = 0;
  let realtimeSeq = 0;

  // DOM Elements
  const dom = {
    modeBadge: document.getElementById("modeBadge"),
    connectionStatus: document.getElementById("connectionStatus"),
    connectionText: document.getElementById("connectionText"),
    soundToggleBtn: document.getElementById("soundToggleBtn"),
    soundIcon: document.getElementById("soundIcon"),
    soundLabel: document.getElementById("soundLabel"),
    refreshBtn: document.getElementById("refreshBtn"),

    countAvailable: document.getElementById("countAvailable"),
    countOccupied: document.getElementById("countOccupied"),
    countOpenOrders: document.getElementById("countOpenOrders"),
    areaFilterTabs: document.getElementById("areaFilterTabs"),
    tablesContainer: document.getElementById("tablesContainer"),
    openOrdersList: document.getElementById("openOrdersList"),

    detailOrderBadge: document.getElementById("detailOrderBadge"),
    orderDetailBody: document.getElementById("orderDetailBody"),

    logCountBadge: document.getElementById("logCountBadge"),
    logFilterTabs: document.getElementById("logFilterTabs"),
    clearLogBtn: document.getElementById("clearLogBtn"),
    realtimeLogList: document.getElementById("realtimeLogList"),
    toastContainer: document.getElementById("toastContainer"),
  };

  // =========================================================================
  // Audio Alert (Web Audio API - không phụ thuộc file âm thanh ngoài)
  // =========================================================================
  let audioCtx = null;

  function ensureAudioContext() {
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (Ctx) {
        audioCtx = new Ctx();
      }
    }
    if (audioCtx && audioCtx.state === "suspended") {
      audioCtx.resume().catch(() => {});
    }
    return audioCtx;
  }

  function playTone(freq, startOffset, duration, volume = 0.14) {
    const ctx = ensureAudioContext();
    if (!ctx) {
      return;
    }
    const now = ctx.currentTime + startOffset;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();

    osc.type = "sine";
    osc.frequency.setValueAtTime(freq, now);

    gain.gain.setValueAtTime(0.001, now);
    gain.gain.exponentialRampToValueAtTime(volume, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.001, now + duration);

    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + duration + 0.02);
  }

  function playAlertSound(type = "new") {
    if (!state.soundEnabled) {
      return;
    }
    try {
      if (type === "new") {
        // 2 nốt chuông cao rõ ràng cho ORDER_CREATED / ORDER_ITEMS_ADDED
        playTone(784, 0, 0.14, 0.15);
        playTone(1046.5, 0.13, 0.24, 0.16);
      } else if (type === "paid") {
        playTone(659.25, 0, 0.12, 0.1);
        playTone(880, 0.11, 0.18, 0.1);
      }
    } catch (_err) {
      // Bỏ qua nếu trình duyệt chặn autoplay trước khi có tương tác
    }
  }

  // =========================================================================
  // Toast & Realtime Log
  // =========================================================================
  function showToast(title, message, variant = "info") {
    const toast = document.createElement("div");
    toast.className = `toast toast--${variant}`;
    toast.innerHTML = `
      <div>
        <div class="toast__title">${escapeHtml(title)}</div>
        <div class="toast__body">${escapeHtml(message)}</div>
      </div>
      <button type="button" class="toast__close" aria-label="Đóng">×</button>
    `;

    const closeBtn = toast.querySelector(".toast__close");
    const removeToast = () => {
      if (toast.parentNode) {
        toast.parentNode.removeChild(toast);
      }
    };
    closeBtn.addEventListener("click", removeToast);
    dom.toastContainer.appendChild(toast);
    while (dom.toastContainer.children.length > MAX_TOASTS) {
      dom.toastContainer.firstElementChild.remove(); // Nhiều order cùng lúc: chỉ giữ thông báo mới nhất
    }
    setTimeout(removeToast, TOAST_DURATION_MS);
  }

  function addLog(eventType, message) {
    const entry = {
      id: Date.now() + Math.random(),
      time: new Date(),
      eventType: String(eventType || "SYSTEM").toUpperCase(),
      message,
    };
    state.logs.unshift(entry);
    if (state.logs.length > MAX_LOG_ENTRIES) {
      state.logs.length = MAX_LOG_ENTRIES;
    }
    renderLogs();
  }

  function matchesLogFilter(eventType) {
    if (state.logFilter === "ALL") {
      return true;
    }
    if (state.logFilter === "ORDER") {
      return eventType.startsWith("ORDER_");
    }
    if (state.logFilter === "TABLE") {
      return eventType.startsWith("TABLE_");
    }
    return eventType === "SYSTEM";
  }

  function renderLogs() {
    const visible = state.logs.filter((item) => matchesLogFilter(item.eventType));
    dom.logCountBadge.textContent = String(state.logs.length);

    if (visible.length === 0) {
      dom.realtimeLogList.innerHTML = `<div class="text-muted" style="padding: 8px 4px;">Chưa có sự kiện nào trong mục này.</div>`;
      return;
    }

    dom.realtimeLogList.innerHTML = visible
      .map(
        (item) => `
      <div class="log-entry">
        <span class="log-entry__time">${escapeHtml(formatTime(item.time))}</span>
        <span class="log-entry__tag log-tag--${escapeHtml(item.eventType)}">${escapeHtml(item.eventType)}</span>
        <span class="log-entry__msg">${escapeHtml(item.message)}</span>
      </div>
    `
      )
      .join("");
  }

  // =========================================================================
  // Helpers đồng bộ state Bàn & Order
  // =========================================================================
  function getOrderTableId(order) {
    if (!order) {
      return null;
    }
    if (order.tableId !== undefined && order.tableId !== null) {
      return order.tableId;
    }
    return order.table && order.table.id !== undefined ? order.table.id : null;
  }

  function getOrderCode(order) {
    return (order && order.orderCode) || `#${order ? order.id : "?"}`;
  }

  function getOrderTableName(order) {
    if (!order) {
      return "";
    }
    if (order.tableName) {
      return order.tableName;
    }
    if (order.table && order.table.name) {
      return order.table.name;
    }
    const tableId = getOrderTableId(order);
    const table = state.tables.find((t) => Number(t.id) === Number(tableId));
    return table ? table.name : `Bàn #${tableId || "?"}`;
  }

  function findOpenOrderForTable(table) {
    if (!table) {
      return null;
    }
    if (table.currentOrder) {
      const byId = state.openOrders.find((o) => Number(o.id) === Number(table.currentOrder.id));
      if (byId) {
        return byId;
      }
    }
    return state.openOrders.find((o) => Number(getOrderTableId(o)) === Number(table.id)) || null;
  }

  function calcOrderTotal(order) {
    if (!order) {
      return 0;
    }
    if (typeof order.total === "number") {
      return order.total;
    }
    if (Array.isArray(order.items)) {
      return order.items.reduce((sum, item) => {
        const price = Number(item.unitPrice ?? 0);
        const qty = Number(item.quantity ?? 0);
        return sum + price * qty;
      }, 0);
    }
    return 0;
  }

  function upsertOpenOrder(order) {
    if (!order || order.id === undefined) {
      return;
    }
    const idx = state.openOrders.findIndex((o) => Number(o.id) === Number(order.id));
    if (String(order.status || "OPEN").toUpperCase() === "PAID") {
      if (idx !== -1) {
        state.openOrders.splice(idx, 1);
      }
      return;
    }
    if (idx !== -1) {
      state.openOrders[idx] = { ...state.openOrders[idx], ...order };
    } else {
      state.openOrders.unshift(order);
    }
  }

  function flashTable(tableId) {
    if (!tableId) {
      return;
    }
    const key = Number(tableId);
    state.flashedTableIds.add(key);
    setTimeout(() => {
      state.flashedTableIds.delete(key);
    }, 1500);
  }

  // =========================================================================
  // Rendering: Left Zone (Sơ đồ bàn & Order đang mở)
  // =========================================================================
  function renderAreaTabs() {
    const areas = ["ALL", ...new Set(state.tables.map((t) => t.area || "Khu chung"))];
    if (!areas.includes(state.selectedArea)) {
      state.selectedArea = "ALL";
    }

    dom.areaFilterTabs.innerHTML = areas
      .map((area) => {
        const label = area === "ALL" ? "Tất cả khu vực" : area;
        const activeClass = state.selectedArea === area ? "is-active" : "";
        return `<button type="button" class="filter-tab ${activeClass}" data-area="${escapeHtml(area)}">${escapeHtml(label)}</button>`;
      })
      .join("");
  }

  function renderTables() {
    const availableCount = state.tables.filter((t) => normalizeTableStatus(t.status) === "AVAILABLE").length;
    const occupiedCount = state.tables.length - availableCount;

    dom.countAvailable.textContent = String(availableCount);
    dom.countOccupied.textContent = String(occupiedCount);
    dom.countOpenOrders.textContent = String(state.openOrders.length);

    renderAreaTabs();

    const filteredTables =
      state.selectedArea === "ALL"
        ? state.tables
        : state.tables.filter((t) => (t.area || "Khu chung") === state.selectedArea);

    if (filteredTables.length === 0) {
      dom.tablesContainer.innerHTML = `<div class="empty-hint">${
        state.tables.length === 0 ? "Chưa có dữ liệu bàn." : "Không có bàn nào trong khu vực này."
      }</div>`;
      return;
    }

    // Nhóm bàn theo area
    const grouped = new Map();
    filteredTables.forEach((table) => {
      const area = table.area || "Khu chung";
      if (!grouped.has(area)) {
        grouped.set(area, []);
      }
      grouped.get(area).push(table);
    });

    const htmlParts = [];
    grouped.forEach((tablesInArea, areaName) => {
      const cardsHtml = tablesInArea
        .map((table) => {
          const normStatus = normalizeTableStatus(table.status);
          const isOccupied = normStatus === "OCCUPIED";
          const openOrder = findOpenOrderForTable(table);
          const isSelected = Number(state.selectedTableId) === Number(table.id);
          const isFlashed = state.flashedTableIds.has(Number(table.id));

          const classes = [
            "table-card",
            isOccupied ? "table-card--occupied" : "table-card--available",
            isSelected ? "is-selected" : "",
            isFlashed ? "table-card--flash" : "",
          ]
            .filter(Boolean)
            .join(" ");

          const statusLabel = isOccupied ? "Có khách" : "Trống";
          const totalText = openOrder ? formatMoney(calcOrderTotal(openOrder)) : `${table.capacity || 4} chỗ`;
          const timeText = openOrder ? formatElapsed(openOrder.createdAt) : "Sẵn sàng";

          return `
            <button type="button" class="${classes}" data-table-id="${escapeHtml(table.id)}">
              <div class="table-card__top">
                <span class="table-card__name">${escapeHtml(table.name)}</span>
                <span class="table-card__status">${statusLabel}</span>
              </div>
              <div class="table-card__meta">
                <span>${escapeHtml(timeText)}</span>
                <span class="${openOrder ? "table-card__amount tabular-nums" : ""}">${escapeHtml(totalText)}</span>
              </div>
            </button>
          `;
        })
        .join("");

      htmlParts.push(`
        <div class="area-group">
          <h3 class="area-group__title">${escapeHtml(areaName)} (${tablesInArea.length})</h3>
          <div class="tables-grid">${cardsHtml}</div>
        </div>
      `);
    });

    dom.tablesContainer.innerHTML = htmlParts.join("");
  }

  function renderOpenOrders() {
    if (state.openOrders.length === 0) {
      dom.openOrdersList.innerHTML = `<div class="empty-hint">Hiện chưa có order nào đang mở.</div>`;
      return;
    }

    const selectedOrderId = state.selectedOrder ? Number(state.selectedOrder.id) : null;
    dom.openOrdersList.innerHTML = state.openOrders
      .map((order) => {
        const isSelected = selectedOrderId === Number(order.id);
        const tableName = getOrderTableName(order);
        const itemCount = Array.isArray(order.items)
          ? order.items.reduce((sum, i) => sum + Number(i.quantity || 0), 0)
          : 0;
        const waiter = order.waiterName || "Nhân viên";

        return `
          <button type="button" class="order-chip ${isSelected ? "is-selected" : ""}" data-order-id="${escapeHtml(order.id)}">
            <div>
              <div class="order-chip__title">${escapeHtml(getOrderCode(order))} • ${escapeHtml(tableName)}</div>
              <div class="order-chip__sub">${escapeHtml(waiter)} • ${itemCount} món • ${escapeHtml(formatTime(order.createdAt, { includeSeconds: false }))}</div>
            </div>
            <div class="order-chip__total tabular-nums">${escapeHtml(formatMoney(calcOrderTotal(order)))}</div>
          </button>
        `;
      })
      .join("");
  }

  // =========================================================================
  // Rendering: Right Zone (Chi tiết Order & Thanh toán WEB-04)
  // =========================================================================
  function renderOrderDetailEmpty(title = "Chưa chọn order", description = "") {
    dom.detailOrderBadge.hidden = true;
    const desc =
      description ||
      "Nhấn vào một <strong>bàn đang có khách</strong> hoặc chọn một mục trong <strong>Order đang mở</strong> để xem chi tiết món và thanh toán.";
    dom.orderDetailBody.innerHTML = `
      <div class="empty-state">
        <div class="empty-state__icon">🧾</div>
        <h3>${escapeHtml(title)}</h3>
        <p>${desc}</p>
      </div>
    `;
  }

  function renderOrderDetail(order) {
    if (!order) {
      renderOrderDetailEmpty();
      return;
    }

    const statusUpper = String(order.status || "OPEN").toUpperCase();
    const isPaid = statusUpper === "PAID";

    dom.detailOrderBadge.hidden = false;
    dom.detailOrderBadge.textContent = isPaid ? "ĐÃ THANH TOÁN" : "OPEN";
    dom.detailOrderBadge.className = `badge ${isPaid ? "badge--paid" : "badge--open"}`;

    const tableName = getOrderTableName(order);
    const items = Array.isArray(order.items) ? order.items : [];
    const totalQty = items.reduce((sum, i) => sum + Number(i.quantity || 0), 0);
    const totalAmount = calcOrderTotal(order);

    const rowsHtml =
      items.length === 0
        ? `<tr><td colspan="4" style="text-align:center;color:#64748b;padding:18px;">Order chưa có món nào.</td></tr>`
        : items
            .map((item) => {
              const name = item.itemName || `Món #${item.menuItemId || ""}`;
              const qty = Number(item.quantity || 0);
              const unitPrice = Number(item.unitPrice ?? 0);
              const lineTotal = Number(item.lineTotal ?? qty * unitPrice);
              const noteHtml = item.note ? `<div class="item-note">Ghi chú: ${escapeHtml(item.note)}</div>` : "";
              return `
                <tr>
                  <td>
                    <div><strong>${escapeHtml(name)}</strong></div>
                    ${noteHtml}
                  </td>
                  <td class="num-col tabular-nums">×${qty}</td>
                  <td class="num-col tabular-nums">${escapeHtml(formatMoney(unitPrice))}</td>
                  <td class="num-col tabular-nums"><strong>${escapeHtml(formatMoney(lineTotal))}</strong></td>
                </tr>
              `;
            })
            .join("");

    const paymentSectionHtml = isPaid
      ? `
        <div class="empty-hint" style="background:#ecfdf5;border-color:#a7f3d0;color:#065f46;">
          Order ${escapeHtml(getOrderCode(order))} đã được thanh toán (${order.paymentMethod === "TRANSFER" ? "Chuyển khoản" : "Tiền mặt"}) lúc ${escapeHtml(formatTime(order.paidAt))}.
        </div>
      `
      : `
        <div class="payment-box">
          <div class="payment-box__label">Phương thức thanh toán</div>
          <div class="payment-methods">
            <label class="pay-option ${state.paymentMethod === "CASH" ? "is-checked" : ""}">
              <input type="radio" name="paymentMethod" value="CASH" ${state.paymentMethod === "CASH" ? "checked" : ""} />
              <span>💵 Tiền mặt (CASH)</span>
            </label>
            <label class="pay-option ${state.paymentMethod === "TRANSFER" ? "is-checked" : ""}">
              <input type="radio" name="paymentMethod" value="TRANSFER" ${state.paymentMethod === "TRANSFER" ? "checked" : ""} />
              <span>🏦 Chuyển khoản (TRANSFER)</span>
            </label>
          </div>
          <button id="payOrderBtn" type="button" class="btn btn--pay" ${state.isPaying ? "disabled" : ""}>
            ${state.isPaying ? "Đang xử lý thanh toán..." : `✓ Thanh toán ${formatMoney(totalAmount)}`}
          </button>
        </div>
      `;

    dom.orderDetailBody.innerHTML = `
      <div class="detail-meta-card">
        <div class="detail-meta-item">
          <span>Bàn / Order</span>
          <strong>${escapeHtml(tableName)} • ${escapeHtml(getOrderCode(order))}</strong>
        </div>
        <div class="detail-meta-item">
          <span>Nhân viên phục vụ</span>
          <strong>${escapeHtml(order.waiterName || "Không rõ")}</strong>
        </div>
        <div class="detail-meta-item">
          <span>Giờ tạo</span>
          <strong>${escapeHtml(formatTime(order.createdAt))} (${escapeHtml(formatElapsed(order.createdAt))})</strong>
        </div>
        <div class="detail-meta-item">
          <span>Ghi chú</span>
          <strong>${escapeHtml(order.note || "—")}</strong>
        </div>
      </div>

      <div class="detail-items-wrap">
        <table class="items-table">
          <thead>
            <tr>
              <th>Món</th>
              <th class="num-col">SL</th>
              <th class="num-col">Đơn giá</th>
              <th class="num-col">Thành tiền</th>
            </tr>
          </thead>
          <tbody>
            ${rowsHtml}
          </tbody>
        </table>
      </div>

      <div class="detail-summary">
        <div class="detail-summary__row">
          <span>Tổng số lượng</span>
          <strong class="tabular-nums">${totalQty} món</strong>
        </div>
        <div class="detail-summary__total">
          <span>TỔNG THANH TOÁN</span>
          <strong class="tabular-nums">${escapeHtml(formatMoney(totalAmount))}</strong>
        </div>
      </div>

      ${paymentSectionHtml}
    `;
  }

  function renderAll() {
    renderTables();
    renderOpenOrders();
    if (state.selectedOrder) {
      renderOrderDetail(state.selectedOrder);
    }
  }

  // =========================================================================
  // Data Loading & Selection
  // =========================================================================
  async function loadInitialData({ isReconnect = false } = {}) {
    const seq = ++loadSeq;
    const realtimeAtStart = realtimeSeq;
    try {
      const [tables, openOrders] = await Promise.all([
        ApiClient.getTables(),
        ApiClient.getOrders("OPEN"),
      ]);

      if (seq !== loadSeq) {
        return; // Đã có lần tải mới hơn
      }
      if (realtimeAtStart !== realtimeSeq) {
        // Có sự kiện đến trong lúc tải: kết quả này có thể đã cũ nên tải lại
        await loadInitialData({ isReconnect });
        return;
      }

      state.tables = Array.isArray(tables) ? tables : [];
      state.openOrders = Array.isArray(openOrders) ? openOrders : [];

      renderAll();

      // Lấy lại order đang xem: có thể đã thêm món hoặc đã thanh toán trong lúc mất kết nối
      if (state.selectedOrder) {
        await selectOrder(state.selectedOrder.id, { silentError: true });
      }

      if (isReconnect) {
        showToast("Đã đồng bộ lại dữ liệu", "Sơ đồ bàn và danh sách order đã được cập nhật từ server.", "success");
      }
    } catch (err) {
      if (seq !== loadSeq) {
        return;
      }
      renderAll();
      const msg = err && err.message ? err.message : "Không tải được dữ liệu từ máy chủ";
      addLog("SYSTEM", `Lỗi tải dữ liệu: ${msg}`);
      showToast("Lỗi tải dữ liệu", msg, "error");
    }
  }

  async function selectOrder(orderId, { silentError = false } = {}) {
    const seq = ++selectSeq;
    const realtimeAtStart = realtimeSeq;
    try {
      const detail = await ApiClient.getOrderById(orderId);
      if (seq !== selectSeq) {
        return; // Thu ngân đã chọn bàn/order khác
      }
      if (realtimeAtStart !== realtimeSeq) {
        await selectOrder(orderId, { silentError });
        return;
      }
      state.selectedOrder = detail;
      state.selectedTableId = getOrderTableId(detail);
      upsertOpenOrder(detail);
      renderAll();
    } catch (err) {
      if (seq === selectSeq && err.errorCode === "NOT_FOUND") {
        state.selectedOrder = null;
        state.selectedTableId = null;
        renderAll();
        renderOrderDetailEmpty();
      }
      if (!silentError) {
        showToast("Không mở được order", err.message || "Lỗi tải chi tiết order", "error");
      }
    }
  }

  async function handleTableClick(tableId) {
    const table = state.tables.find((t) => Number(t.id) === Number(tableId));
    if (!table) {
      return;
    }
    state.selectedTableId = table.id;

    const openOrder = findOpenOrderForTable(table);
    if (openOrder) {
      await selectOrder(openOrder.id);
    } else if (table.currentOrder) {
      await selectOrder(table.currentOrder.id);
    } else {
      selectSeq += 1;
      state.selectedOrder = null;
      renderAll();
      renderOrderDetailEmpty(
        `${table.name} đang trống`,
        `Khu vực ${escapeHtml(table.area || "Khu chung")} • Sức chứa ${escapeHtml(table.capacity || 4)} người. Chưa có order đang mở.`
      );
    }
  }

  async function handlePaySelectedOrder() {
    if (!state.selectedOrder || state.isPaying) {
      return;
    }
    const orderId = state.selectedOrder.id;
    const orderCode = getOrderCode(state.selectedOrder);
    state.isPaying = true;
    renderOrderDetail(state.selectedOrder);

    try {
      const paidOrder = await ApiClient.payOrder(orderId, state.paymentMethod);
      // Cập nhật ngay theo response; sự kiện ORDER_PAID đến sau được chống trùng theo id
      handleOrderPaidEvent(paidOrder);
    } catch (err) {
      showToast("Thanh toán thất bại", err.message || "Vui lòng thử lại", "error");
      addLog("SYSTEM", `Thanh toán order ${orderCode} thất bại: ${err.message}`);
      if (err.errorCode === "ORDER_ALREADY_PAID" || err.errorCode === "NOT_FOUND") {
        await loadInitialData(); // Màn hình đang cũ hơn server
      }
    } finally {
      state.isPaying = false;
      if (state.selectedOrder) {
        renderOrderDetail(state.selectedOrder);
      }
    }
  }

  // =========================================================================
  // Xử lý sự kiện STOMP Realtime (WEB-03, WEB-04, WEB-05)
  // =========================================================================
  function handleOrderPaidEvent(orderData) {
    if (!orderData || orderData.id === undefined) {
      return;
    }
    realtimeSeq += 1;
    const orderId = Number(orderData.id);
    const orderCode = getOrderCode(orderData);
    const isDuplicateNotification = state.recentlyPaidOrderIds.has(orderId);
    state.recentlyPaidOrderIds.add(orderId);
    setTimeout(() => {
      state.recentlyPaidOrderIds.delete(orderId);
    }, 5000);

    const tableId = getOrderTableId(orderData);
    const tableName = getOrderTableName(orderData);

    state.openOrders = state.openOrders.filter((o) => Number(o.id) !== orderId);

    const table = state.tables.find((t) => Number(t.id) === Number(tableId));
    const hasNewerOrder = state.openOrders.some((o) => Number(getOrderTableId(o)) === Number(tableId));
    if (table && !hasNewerOrder) {
      table.status = "AVAILABLE";
      table.currentOrder = null;
      flashTable(table.id);
    }

    if (state.selectedOrder && Number(state.selectedOrder.id) === orderId) {
      state.selectedOrder = {
        ...state.selectedOrder,
        ...orderData,
        status: "PAID",
      };
    }

    renderAll();

    if (!isDuplicateNotification) {
      const methodLabel = orderData.paymentMethod === "TRANSFER" ? "Chuyển khoản" : "Tiền mặt";
      const totalStr = formatMoney(calcOrderTotal(orderData));
      playAlertSound("paid");
      showToast("Thanh toán thành công", `${orderCode} (${tableName}) • ${totalStr} (${methodLabel})`, "success");
      addLog("ORDER_PAID", `Order ${orderCode} tại ${tableName} đã thanh toán ${totalStr} (${methodLabel}).`);
    }
  }

  function handleOrderSocketEvent({ eventType, data }) {
    realtimeSeq += 1;
    if (eventType === "ORDER_CREATED") {
      if (!data || data.id === undefined) {
        loadInitialData();
        return;
      }
      upsertOpenOrder(data);
      const tableId = getOrderTableId(data);
      const table = state.tables.find((t) => Number(t.id) === Number(tableId));
      if (table) {
        table.status = "OCCUPIED";
        table.currentOrder = data;
        flashTable(table.id);
      }
      // Đang xem đúng bàn trống này thì mở luôn order vừa tạo
      if (!state.selectedOrder && Number(state.selectedTableId) === Number(tableId)) {
        state.selectedOrder = data;
      }

      renderAll();
      playAlertSound("new");
      const tableName = getOrderTableName(data);
      const totalStr = formatMoney(calcOrderTotal(data));
      showToast("Order mới!", `${tableName} (${getOrderCode(data)}) • ${data.waiterName || "Nhân viên"} • ${totalStr}`, "warning");
      addLog("ORDER_CREATED", `Order ${getOrderCode(data)} mới tại ${tableName} (${data.waiterName || "NV"}), tổng ${totalStr}.`);
      return;
    }

    if (eventType === "ORDER_ITEMS_ADDED") {
      if (!data || data.id === undefined) {
        loadInitialData();
        return;
      }
      upsertOpenOrder(data);
      const tableId = getOrderTableId(data);
      flashTable(tableId);

      if (state.selectedOrder && Number(state.selectedOrder.id) === Number(data.id)) {
        state.selectedOrder = { ...state.selectedOrder, ...data };
      }

      renderAll();
      playAlertSound("new");
      const tableName = getOrderTableName(data);
      const totalStr = formatMoney(calcOrderTotal(data));
      showToast("Thêm món vào order", `${tableName} (${getOrderCode(data)}) vừa gọi thêm món • Tổng mới: ${totalStr}`, "info");
      addLog("ORDER_ITEMS_ADDED", `Order ${getOrderCode(data)} (${tableName}) vừa thêm món. Tổng hiện tại: ${totalStr}.`);
      return;
    }

    if (eventType === "ORDER_PAID") {
      handleOrderPaidEvent(data);
      return;
    }

    addLog(eventType, `Nhận sự kiện order: ${JSON.stringify(data)}`);
  }

  function handleTableSocketEvent({ eventType, data }) {
    realtimeSeq += 1;

    // Hợp đồng: data = { tableId, status } (sự kiện TABLE_STATUS_CHANGED)
    if (eventType === "TABLE_STATUS_CHANGED" && data && data.tableId !== undefined) {
      const table = state.tables.find((t) => Number(t.id) === Number(data.tableId));
      if (table) {
        table.status = data.status;
        if (normalizeTableStatus(data.status) === "AVAILABLE") {
          table.currentOrder = null;
        }
      }
      flashTable(data.tableId);
      renderAll();

      const statusText = normalizeTableStatus(data.status) === "OCCUPIED" ? "Có khách" : "Trống";
      const tableName = table ? table.name : `Bàn #${data.tableId}`;
      addLog("TABLE_STATUS_CHANGED", `${tableName} chuyển sang trạng thái: ${statusText}.`);
      return;
    }

    addLog(eventType, `Nhận sự kiện bàn: ${JSON.stringify(data)}`);
    loadInitialData();
  }

  function updateConnectionStatusUI(status, detail) {
    dom.connectionStatus.className = `conn-pill conn-pill--${status}`;
    dom.connectionText.textContent = detail || status;
  }

  // =========================================================================
  // Event Listeners & Initialization
  // =========================================================================
  function bindEvents() {
    // Mở khóa AudioContext sau thao tác đầu tiên của thu ngân
    document.addEventListener("pointerdown", ensureAudioContext, { once: true });

    dom.soundToggleBtn.addEventListener("click", () => {
      state.soundEnabled = !state.soundEnabled;
      dom.soundIcon.textContent = state.soundEnabled ? "🔔" : "🔕";
      dom.soundLabel.textContent = state.soundEnabled ? "Âm báo: Bật" : "Âm báo: Tắt";
      if (state.soundEnabled) {
        playAlertSound("paid");
      }
    });

    dom.refreshBtn.addEventListener("click", () => {
      addLog("SYSTEM", "Thu ngân làm mới dữ liệu thủ công.");
      loadInitialData();
    });

    dom.areaFilterTabs.addEventListener("click", (e) => {
      const btn = e.target.closest("[data-area]");
      if (!btn) {
        return;
      }
      state.selectedArea = btn.getAttribute("data-area");
      renderTables();
    });

    dom.tablesContainer.addEventListener("click", (e) => {
      const card = e.target.closest("[data-table-id]");
      if (!card) {
        return;
      }
      handleTableClick(card.getAttribute("data-table-id"));
    });

    dom.openOrdersList.addEventListener("click", (e) => {
      const chip = e.target.closest("[data-order-id]");
      if (!chip) {
        return;
      }
      selectOrder(chip.getAttribute("data-order-id"));
    });

    dom.orderDetailBody.addEventListener("change", (e) => {
      if (e.target && e.target.name === "paymentMethod") {
        state.paymentMethod = e.target.value;
        renderOrderDetail(state.selectedOrder);
      }
    });

    dom.orderDetailBody.addEventListener("click", (e) => {
      if (e.target && e.target.closest("#payOrderBtn")) {
        handlePaySelectedOrder();
      }
    });

    dom.logFilterTabs.addEventListener("click", (e) => {
      const btn = e.target.closest("[data-log-filter]");
      if (!btn) {
        return;
      }
      state.logFilter = btn.getAttribute("data-log-filter");
      dom.logFilterTabs.querySelectorAll(".filter-tab").forEach((el) => {
        el.classList.toggle("is-active", el === btn);
      });
      renderLogs();
    });

    dom.clearLogBtn.addEventListener("click", () => {
      state.logs = [];
      renderLogs();
    });
  }

  function init() {
    if (USE_MOCK) {
      dom.modeBadge.textContent = "MOCK MODE";
      dom.modeBadge.className = "badge badge--mock";
    } else {
      dom.modeBadge.textContent = "LIVE API";
      dom.modeBadge.className = "badge badge--live";
    }

    bindEvents();
    renderLogs();
    loadInitialData();

    SocketClient.connect({
      onStatusChange: updateConnectionStatusUI,
      onTableEvent: handleTableSocketEvent,
      onOrderEvent: handleOrderSocketEvent,
      onConnected: ({ isReconnect }) => loadInitialData({ isReconnect }),
      onLog: addLog,
    });

    // Cập nhật hiển thị thời gian trôi qua mỗi 30 giây
    setInterval(() => {
      if (state.tables.length > 0) {
        renderTables();
        renderOpenOrders();
      }
    }, 30000);
  }

  document.addEventListener("DOMContentLoaded", init);
})();
