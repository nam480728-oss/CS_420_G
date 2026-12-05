# mobile/ – App nhân viên phục vụ (React Native – Expo)

**Chủ sở hữu:** Thịnh. Chỉ Thịnh sửa thư mục này.

## Trước khi code
1. Đọc [`docs/CONVENTIONS.md`](../docs/CONVENTIONS.md) và [`docs/API.md`](../docs/API.md).
2. Lấy dữ liệu mẫu ở [`docs/mock/`](../docs/mock/), copy vào `src/services/mock/`.
3. Bắt đầu với `USE_MOCK = true`, khi Nam báo API xong thì đổi sang `false`.

## Khởi tạo project
Chạy ở **gốc repo** (giữ lại file README này):

```bash
npx create-expo-app@latest mobile --template blank
```

Nếu lệnh báo thư mục đã tồn tại, tạm đổi tên README này ra ngoài, tạo project xong rồi chép lại.

## Công nghệ
React Native (Expo), React Navigation, axios, @stomp/stompjs, AsyncStorage.

## Cấu trúc dự kiến
```
mobile/
├── App.js
└── src/
    ├── config.js          # API_BASE_URL, WS_URL, USE_MOCK, WAITERS
    ├── services/
    │   ├── api.js         # axios, đọc khung {success, message, errorCode, data}
    │   ├── socket.js      # STOMP: /topic/tables, /topic/orders
    │   └── mock/          # copy từ docs/mock
    ├── screens/
    ├── components/
    └── utils/             # formatMoney, formatTime
```

## Task
| Task | Hạn | Nội dung |
|---|---|---|
| APP-01 | T2 30/11 | Khởi tạo Expo + React Navigation; `config.js`; `api.js`; copy mock; utils |
| APP-02 | T3 01/12 | Chọn nhân viên (AsyncStorage) + Sơ đồ bàn theo `area`, màu theo `status` |
| APP-03 | T3 01/12 | Chọn món theo tab `category`, món `available=false` làm mờ, giỏ món |
| APP-04 ⭐ | T4 02/12 | Gửi order (`POST /orders` hoặc `POST /orders/{id}/items`), xử lý 400/409, Chi tiết bàn |
| APP-05 | T5 03/12 | `socket.js`, nhận `ORDER_PAID`, banner mất kết nối, kết nối lại thì gọi lại `GET /tables` |
| APP-06 | T6 04/12 | Tắt mock, test qua LAN, bật cleartext HTTP, build APK |

⭐ = lõi demo, phải chạy được tối T4 02/12.

## Lưu ý
- Điện thoại **không dùng `localhost`**, dùng IP LAN máy server.
- STOMP trên React Native cần thêm `forceBinaryWSFrames: true, appendMissingNULLonIncoming: true` và `reconnectDelay: 3000`.
- Không commit `node_modules/`, `.expo/`, `*.apk`.

## Cách chạy
```bash
cd mobile
npm install
npx expo start      # quét QR bằng Expo Go (điện thoại cùng Wi-Fi với máy tính)
```

## Đổi server
Trong App, ở Sơ đồ bàn bấm dòng có ⚙ → nhập IP máy server → **Kết nối server**.
App thử `/health` trước khi lưu. Nút **Dùng dữ liệu mẫu** để quay về mock.
IP mặc định nằm ở `src/config.js`.

## Build APK
```bash
npx eas-cli@latest login
npx eas-cli@latest build -p android --profile preview
```
`app.json` đã bật HTTP thường (cleartext) cho Android. Build lỗi hoặc không kịp thì demo bằng Expo Go.

## Chưa có back-end
Chạy server giả: xem [`mock-server/README.md`](mock-server/README.md).
