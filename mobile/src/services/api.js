// Mọi màn hình chỉ gọi hàm trong file này. Lỗi luôn có dạng { code, message }.
import axios from 'axios';
import * as mock from './mockServer';
import { apiUrl, isMock } from './server';

const http = axios.create({ timeout: 8000 });
http.interceptors.request.use((config) => ({ ...config, baseURL: config.baseURL || apiUrl() }));

async function call(request) {
  try {
    const res = await request; // { success, message, errorCode, data }
    return res.data.data;
  } catch (e) {
    const body = e.response?.data;
    throw {
      code: body?.errorCode || 'NETWORK',
      message: body?.message || 'Không kết nối được server',
    };
  }
}

export const getTables = () => (isMock() ? mock.getTables() : call(http.get('/tables')));

export const getMenuItems = () =>
  isMock() ? mock.getMenuItems() : call(http.get('/menu-items'));

export const getOrder = (id) => (isMock() ? mock.getOrder(id) : call(http.get(`/orders/${id}`)));

export const createOrder = (body) =>
  isMock() ? mock.createOrder(body) : call(http.post('/orders', body));

export const addItems = (orderId, items) =>
  isMock() ? mock.addItems(orderId, items) : call(http.post(`/orders/${orderId}/items`, { items }));

// Thử một địa chỉ trước khi lưu
export const checkHealth = (address) =>
  call(http.get('/health', { baseURL: apiUrl(address) }));
