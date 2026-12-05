// Mọi màn hình chỉ gọi hàm trong file này. Lỗi luôn có dạng { code, message }.
import axios from 'axios';
import { API_BASE_URL, USE_MOCK } from '../config';
import * as mock from './mockServer';

const http = axios.create({ baseURL: API_BASE_URL, timeout: 8000 });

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

export const getTables = () => (USE_MOCK ? mock.getTables() : call(http.get('/tables')));

export const getMenuItems = () =>
  USE_MOCK ? mock.getMenuItems() : call(http.get('/menu-items'));

export const getOrder = (id) => (USE_MOCK ? mock.getOrder(id) : call(http.get(`/orders/${id}`)));

export const createOrder = (body) =>
  USE_MOCK ? mock.createOrder(body) : call(http.post('/orders', body));

export const addItems = (orderId, items) =>
  USE_MOCK ? mock.addItems(orderId, items) : call(http.post(`/orders/${orderId}/items`, { items }));
