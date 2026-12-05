// Địa chỉ server đang dùng. Chuỗi rỗng = chạy dữ liệu mẫu (mock).
import AsyncStorage from '@react-native-async-storage/async-storage';
import { DEFAULT_SERVER, USE_MOCK } from '../config';

const KEY = 'serverAddress';
let server = USE_MOCK ? '' : DEFAULT_SERVER;

export const getServer = () => server;
export const isMock = () => !server;

// IP trần thì thêm cổng 8080; tên miền (link) giữ nguyên
const host = (address) => (/^(localhost|[\d.]+)$/.test(address) ? `${address}:8080` : address);
export const apiUrl = (address = server) => `http://${host(address)}/api/v1`;
export const wsUrl = () => `ws://${host(server)}/ws`;

// Chấp nhận cả khi người dùng dán "http://192.168.1.14:8080/"
export const cleanAddress = (text) =>
  text.trim().replace(/^[a-z]+:\/\//i, '').replace(/\/.*$/, '');

export async function loadServer() {
  const saved = await AsyncStorage.getItem(KEY);
  if (saved !== null) server = saved;
}

export async function saveServer(address) {
  server = address;
  await AsyncStorage.setItem(KEY, address);
}
