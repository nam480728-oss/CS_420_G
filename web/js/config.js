/**
 * Cấu hình kết nối Web Thu ngân.
 * Khi test qua máy khác trong mạng LAN, có 2 cách trỏ tới máy chạy Back-end:
 *   1. Thêm vào địa chỉ trang: index.html?server=192.168.1.23 (không phải sửa code)
 *   2. Thay "localhost" ở DEFAULT_SERVER bằng IP LAN
 */
const DEFAULT_SERVER = "localhost";
const SERVER = new URLSearchParams(window.location.search).get("server") || DEFAULT_SERVER;
const SERVER_HOST = SERVER.includes(":") ? SERVER : `${SERVER}:8080`;

const API_BASE_URL = `http://${SERVER_HOST}/api/v1`;
const WS_URL = `ws://${SERVER_HOST}/ws`;
const USE_MOCK = false;

const SOCKET_RECONNECT_DELAY_MS = 3000;
const TOAST_DURATION_MS = 4500;
const MAX_TOASTS = 3;
const MAX_LOG_ENTRIES = 100;
