/**
 * Cấu hình kết nối Web Thu ngân.
 * Khi test qua máy khác trong mạng LAN, thay "localhost" bằng IP LAN của máy chạy Back-end.
 */
const API_BASE_URL = "http://localhost:8080/api/v1";
const WS_URL = "ws://localhost:8080/ws";
const USE_MOCK = false;

const SOCKET_RECONNECT_DELAY_MS = 3000;
const TOAST_DURATION_MS = 4500;
const MAX_LOG_ENTRIES = 100;
