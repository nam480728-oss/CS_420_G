// Mọi màn hình chỉ gọi hàm trong file này. Lỗi luôn có dạng { code, message }.
import axios from 'axios';
import { API_BASE_URL, USE_MOCK } from '../config';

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

// Trả bản sao để màn hình sửa dữ liệu không làm đổi mock gốc
const mock = (response) => Promise.resolve(JSON.parse(JSON.stringify(response.data)));

export const getTables = () =>
  USE_MOCK ? mock(require('./mock/tables.json')) : call(http.get('/tables'));

export const getMenuItems = () =>
  USE_MOCK ? mock(require('./mock/menu-items.json')) : call(http.get('/menu-items'));

export const getOrder = (id) =>
  USE_MOCK ? mock(require('./mock/order.json')) : call(http.get(`/orders/${id}`));

// Chế độ mock chỉ trả order mẫu, không lưu gì
export const createOrder = (body) =>
  USE_MOCK ? mock(require('./mock/order.json')) : call(http.post('/orders', body));

export const addItems = (orderId, items) =>
  USE_MOCK
    ? mock(require('./mock/order.json'))
    : call(http.post(`/orders/${orderId}/items`, { items }));
