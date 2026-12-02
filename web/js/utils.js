/**
 * Các hàm tiện ích dùng chung cho Web Thu ngân.
 */

/**
 * Định dạng số tiền sang tiền tệ Việt Nam (VD: 125.000 ₫).
 * @param {number|string|null|undefined} amount
 * @returns {string}
 */
function formatMoney(amount) {
  const numeric = Number(amount);
  if (!Number.isFinite(numeric)) {
    return "0 ₫";
  }
  return new Intl.NumberFormat("vi-VN").format(Math.round(numeric)) + " ₫";
}

/**
 * Định dạng chuỗi thời gian ISO / timestamp sang HH:mm:ss hoặc HH:mm.
 * @param {string|number|Date|null|undefined} input
 * @param {{ includeSeconds?: boolean }} [options]
 * @returns {string}
 */
function formatTime(input, options = {}) {
  const { includeSeconds = true } = options;
  if (!input) {
    return "--:--";
  }
  const date = input instanceof Date ? input : new Date(input);
  if (Number.isNaN(date.getTime())) {
    return String(input);
  }
  return date.toLocaleTimeString("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    ...(includeSeconds ? { second: "2-digit" } : {}),
    hour12: false,
  });
}

/**
 * Tính thời gian trôi qua dạng ngắn gọn (VD: "5 phút trước", "Vừa xong").
 * @param {string|number|Date|null|undefined} input
 * @returns {string}
 */
function formatElapsed(input) {
  if (!input) {
    return "";
  }
  const date = input instanceof Date ? input : new Date(input);
  if (Number.isNaN(date.getTime())) {
    return "";
  }
  const diffSec = Math.max(0, Math.floor((Date.now() - date.getTime()) / 1000));
  if (diffSec < 60) {
    return "Vừa xong";
  }
  const diffMin = Math.floor(diffSec / 60);
  if (diffMin < 60) {
    return `${diffMin} phút`;
  }
  const diffHour = Math.floor(diffMin / 60);
  const remMin = diffMin % 60;
  return remMin > 0 ? `${diffHour}g ${remMin}p` : `${diffHour} giờ`;
}

/**
 * Escape HTML để tránh XSS khi hiển thị dữ liệu động từ API/WebSocket.
 * @param {unknown} value
 * @returns {string}
 */
function escapeHtml(value) {
  if (value === null || value === undefined) {
    return "";
  }
  return String(value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

/**
 * Chuẩn hóa trạng thái bàn về 2 nhóm hiển thị chính: AVAILABLE hoặc OCCUPIED.
 * @param {string|undefined|null} status
 * @returns {"AVAILABLE"|"OCCUPIED"}
 */
function normalizeTableStatus(status) {
  const upper = String(status || "AVAILABLE").toUpperCase();
  if (["OCCUPIED", "BUSY", "SERVING", "IN_USE"].includes(upper)) {
    return "OCCUPIED";
  }
  return "AVAILABLE";
}
