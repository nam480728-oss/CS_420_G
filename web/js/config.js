/**
 * Cấu hình kết nối Web Thu ngân. Địa chỉ máy chạy Back-end được chọn như sau:
 *   1. Trang mở từ chính Back-end (http://<IP-LAN>:8080/): dùng luôn địa chỉ đó, không phải cấu hình gì
 *   2. Trang mở bằng Live Server hoặc nhấp đúp: mặc định localhost,
 *      Back-end ở máy khác thì thêm vào địa chỉ trang: index.html?server=192.168.1.23
 */
const BACKEND_PORT = "8080";
const DEFAULT_SERVER = window.location.port === BACKEND_PORT ? window.location.hostname : "localhost";
const SERVER = new URLSearchParams(window.location.search).get("server") || DEFAULT_SERVER;
const SERVER_HOST = SERVER.includes(":") ? SERVER : `${SERVER}:${BACKEND_PORT}`;

const API_BASE_URL = `http://${SERVER_HOST}/api/v1`;
const WS_URL = `ws://${SERVER_HOST}/ws`;
const USE_MOCK = false;

const SOCKET_RECONNECT_DELAY_MS = 3000;
const TOAST_DURATION_MS = 4500;
const MAX_TOASTS = 3;
const MAX_LOG_ENTRIES = 100;
