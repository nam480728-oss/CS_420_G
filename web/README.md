# web/ – Web Thu ngân (HTML/CSS/JS thuần)

**Chủ sở hữu:** Tú. Chỉ Tú sửa thư mục này.

## Trước khi code
1. Đọc [`docs/CONVENTIONS.md`](../docs/CONVENTIONS.md) và [`docs/API.md`](../docs/API.md).
2. Lấy dữ liệu mẫu ở [`docs/mock/`](../docs/mock/).
3. Bắt đầu với `USE_MOCK = true`, khi Nam báo API xong thì đổi sang `false`.

## Chạy
**Cách 1 (dùng khi demo):** chạy `docker compose up -d` ở máy server, rồi mở `http://<IP máy server>:8080/` trên bất kỳ máy nào cùng Wi-Fi. Sửa file trong `web/` xong chỉ cần F5.

**Cách 2 (khi code giao diện):** Mở thư mục repo bằng VS Code, cài extension **Live Server**, chuột phải `web/index.html` → *Open with Live Server* (mặc định cổng 5500).

Backend ở máy khác trong LAN thì thêm IP của máy đó vào địa chỉ trang, không phải sửa code: `http://127.0.0.1:5500/web/index.html?server=192.168.1.23`.

## Thư viện STOMP
`@stomp/stompjs` 7.5.0 (giấy phép Apache-2.0) để sẵn ở `js/vendor/stomp.umd.min.js`, nên Web chạy được khi không có Internet.

## Cấu trúc dự kiến
```
web/
├── index.html
├── css/
├── js/
│   ├── config.js    # API_BASE_URL, WS_URL, USE_MOCK
│   ├── api.js       # fetch, đọc khung {success, message, errorCode, data}
│   ├── vendor/      # thư viện @stomp/stompjs
│   ├── socket.js    # STOMP: /topic/tables, /topic/orders, reconnectDelay 3000
│   ├── utils.js     # formatMoney, formatTime
│   └── mock.js      # dữ liệu mock (từ docs/mock)
└── assets/
```

Layout 3 vùng: sơ đồ bàn (trái), chi tiết order (phải), nhật ký realtime (dưới).

## Task
| Task | Hạn | Nội dung |
|---|---|---|
| WEB-01 | T2 30/11 | Khung `index.html`, `css/`, `js/`, `assets/`; layout 3 vùng |
| WEB-02 | T3 01/12 | Sơ đồ bàn `GET /tables`; danh sách order `GET /orders?status=OPEN` |
| WEB-03 ⭐ | T4 02/12 | Nhận realtime `ORDER_CREATED`/`ORDER_ITEMS_ADDED`/`TABLE_STATUS_CHANGED`, toast + âm báo |
| WEB-04 | T5 03/12 | Chi tiết `GET /orders/{id}`; chọn CASH/TRANSFER; `POST /orders/{id}/pay`; xử lý `ORDER_PAID` |
| WEB-05 | T5 03/12 | Nhật ký realtime, chấm trạng thái kết nối, kết nối lại thì tải lại dữ liệu |
| WEB-06 | T6 04/12 | Tắt mock, test máy khác qua LAN, hoàn thiện giao diện |

⭐ = lõi demo, phải chạy được tối T4 02/12.
