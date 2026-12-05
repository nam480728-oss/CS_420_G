## 4. App điện thoại cho nhân viên phục vụ (Thịnh)

### 4.1 Công nghệ
React Native (Expo), React Navigation (native stack), axios, @stomp/stompjs, AsyncStorage.

App không giữ dữ liệu gốc: mọi thao tác ghi đi qua REST, server là nguồn dữ liệu đúng duy nhất.

### 4.2 Các màn hình

| Màn hình | Chức năng |
|---|---|
| Chọn nhân viên | Chọn tên trong danh sách cố định, lưu bằng AsyncStorage, lần sau vào thẳng Sơ đồ bàn |
| Sơ đồ bàn | Nhóm theo khu vực; xanh là trống, đỏ là có khách kèm số món và tổng tiền; kéo để làm mới |
| Chọn món | Tab theo nhóm món, tăng/giảm số lượng, ghi chú từng món, món hết bị làm mờ, thanh giỏ món |
| Chi tiết bàn | Mã order, nhân viên, giờ vào, danh sách món, tổng tiền, nút Thêm món |
| Server | Nhập địa chỉ server ngay trong App, thử `GET /health` trước khi lưu |

*(Chèn ảnh chụp 4 màn hình chính.)*

### 4.3 Lớp gọi API
- Mọi màn hình chỉ gọi hàm trong `services/api.js`.
- Đọc khung `{success, message, errorCode, data}`; lỗi quy về `{code, message}`, hiển thị `message` của server.
- Bàn trống dùng `POST /orders`, bàn có khách dùng `POST /orders/{id}/items`.
- Nút Gửi bị khóa trong lúc đang gửi để không tạo order trùng.
- Có chế độ dữ liệu mẫu để phát triển song song khi chưa có back-end.

| errorCode | App xử lý |
|---|---|
| `TABLE_OCCUPIED` | Hiện thông báo, quay về Sơ đồ bàn và tải lại |
| `MENU_ITEM_UNAVAILABLE` | Hiện thông báo, tải lại menu, giữ giỏ món |
| `ORDER_NOT_OPEN` | Báo "Bàn đã thanh toán", quay về Sơ đồ bàn |
| Mất mạng | Báo "Không kết nối được server" |

### 4.4 Nhận realtime
- Một kết nối STOMP cho cả App, subscribe `/topic/tables` và `/topic/orders`; App không gửi gì qua WebSocket.
- Sơ đồ bàn nhận sự kiện thì tải lại `GET /tables`.
- Chi tiết bàn cập nhật ngay khi nhận `ORDER_ITEMS_ADDED` của order đang mở.
- Nhận `ORDER_PAID` của bàn đang mở thì đóng màn và báo "Bàn đã thanh toán".
- React Native cần `forceBinaryWSFrames` và `appendMissingNULLonIncoming`.

### 4.5 Mất kết nối và kết nối lại
- Mất kết nối: hiện banner đỏ, thử lại mỗi 3 giây (`reconnectDelay`), heartbeat 10 giây.
- Kết nối lại: ẩn banner và gọi lại REST để lấy những thay đổi đã bỏ lỡ.

### 4.6 Chạy trên máy thật
- Điện thoại và máy server cùng mạng LAN, dùng IP của máy server (không dùng `localhost`).
- Chạy bằng Expo Go; cấu hình build APK nằm trong `eas.json`, đã bật HTTP thường (cleartext) cho Android.
