// IP LAN của máy chạy server (không dùng localhost trên điện thoại).
// Đổi được ngay trong App ở màn "Server", không cần sửa code.
const SERVER_IP = '192.168.1.14';

export const API_BASE_URL = `http://${SERVER_IP}:8080/api/v1`;
export const WS_URL = `ws://${SERVER_IP}:8080/ws`;
export const USE_MOCK = true; // giá trị mặc định khi chưa chọn trong App
export const WAITERS = ['Nam', 'Thịnh', 'Tú', 'Nhân viên 4'];
export const DEFAULT_SERVER = SERVER_IP;
