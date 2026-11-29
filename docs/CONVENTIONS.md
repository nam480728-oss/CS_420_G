# Quy ước chung (COM-00)

Cả 3 người (Nam – Back-end, Thịnh – App, Tú – Web) đều theo file này. Chi tiết từng API xem [`API.md`](API.md).

## 1. Cấu hình kết nối của client
App và Web đặt tên biến **giống hệt nhau**:

```js
API_BASE_URL = "http://<IP-LAN>:8080/api/v1"
WS_URL       = "ws://<IP-LAN>:8080/ws"
USE_MOCK     = true     // false khi Nam báo API xong
WAITERS      = ["Nam", "Thịnh", "Tú", "Nhân viên 4"]   // chỉ App dùng
```

| | Web (Tú) | App (Thịnh) |
|---|---|---|
| File config | `web/js/config.js` | `mobile/src/config.js` |
| `<IP-LAN>` | `localhost` nếu chạy cùng máy server, còn lại là IP LAN | **Luôn là IP LAN**, không dùng `localhost` |

- Server lắng nghe ở `0.0.0.0:8080`, nên mọi máy trong cùng Wi-Fi/LAN đều gọi được.
- Lấy IP máy server: Windows `ipconfig`, macOS `ipconfig getifaddr en0`, Linux `hostname -I`.

## 2. Khung response chuẩn (mọi API REST)
```json
{ "success": true,  "message": "OK", "errorCode": null, "data": { } }
{ "success": false, "message": "Bàn đang có khách", "errorCode": "TABLE_OCCUPIED", "data": null }
```
- Mã HTTP: `200` OK · `201` tạo mới (`POST /orders`) · `400` dữ liệu sai · `404` không tìm thấy · `409` xung đột nghiệp vụ · `500` lỗi server.
- Client rẽ nhánh theo `errorCode`, hiển thị `message` cho người dùng.

| errorCode | HTTP | Khi nào | message mẫu |
|---|---|---|---|
| `VALIDATION_ERROR` | 400 | Body/param sai, thiếu field, quantity ≤ 0, items rỗng | "Dữ liệu không hợp lệ: items không được rỗng" |
| `NOT_FOUND` | 404 | Không có bàn / món / order theo id | "Không tìm thấy order 99" |
| `TABLE_OCCUPIED` | 409 | Mở order cho bàn đã có order OPEN | "Bàn 05 đang có khách" |
| `MENU_ITEM_UNAVAILABLE` | 400 | Món có `available=false` | "Món Bánh xèo đã hết" |
| `ORDER_NOT_OPEN` | 409 | Thêm món vào order đã thanh toán | "Order OD-0007 đã đóng" |
| `ORDER_ALREADY_PAID` | 409 | Thanh toán lại order đã PAID | "Order OD-0007 đã được thanh toán" |
| `INTERNAL_ERROR` | 500 | Lỗi không lường trước | "Lỗi hệ thống, vui lòng thử lại" |

## 3. Định dạng
- Field JSON **camelCase tiếng Anh**, khóa chính `id` (số nguyên). Enum là chuỗi **IN HOA**.
- **Tiền:** số nguyên VND, không có số thập phân. Client tự hiển thị dạng `45.000 ₫`.
  ```js
  const formatMoney = (v) => v.toLocaleString('vi-VN') + ' ₫';   // 45000 → "45.000 ₫"
  ```
- **Thời gian:** giờ Việt Nam, dạng `"2026-12-02T11:02:10"` (không mili-giây, không múi giờ).
  ```js
  const formatTime = (s) => s.slice(11, 16);                       // "2026-12-02T11:02:10" → "11:02"
  ```
- **Trạng thái bàn:** `AVAILABLE` (Trống, `#16A34A`), `OCCUPIED` (Có khách, `#DC2626`).
- **Trạng thái order:** `OPEN`, `PAID`. **Thanh toán:** `CASH`, `TRANSFER`.
- Field luôn có mặt kể cả khi `null`: `currentOrder`, `paidAt`, `paymentMethod`, `errorCode`, `imageUrl`.
- Theme gợi ý: màu chính `#C2410C`, nền `#F9FAFB`, font *Be Vietnam Pro*.

## 4. Mock JSON (`docs/mock/`)
- 5 file bắt buộc: `tables.json`, `menu-items.json`, `order.json`, `orders-open.json`, `ws-order-created.json`.
- 3 file phụ: `ws-order-paid.json`, `ws-table-status-changed.json`, `error-table-occupied.json`.
- File REST là **nguyên response** (`success`, `message`, `errorCode`, `data`). File `ws-*` là **nguyên body message STOMP** `{type, timestamp, data}`.
- Mock khớp 100% với dữ liệu mẫu trong DB (bảng ở `API.md` mục 9), nên đổi `USE_MOCK=false` thì giao diện không vỡ.
- **Đừng sửa file trong `docs/mock/`.** App copy sang `mobile/src/services/mock/`, Web chép vào `web/js/mock.js`. Cần thêm ca mock thì tự làm trong thư mục của mình.
- Cách dùng gợi ý: lớp `api` có cờ `USE_MOCK`; khi `true` thì trả dữ liệu mock (có thể chờ giả 300 ms), khi `false` thì gọi `API_BASE_URL`. Giao diện chỉ gọi lớp `api`, không biết dữ liệu đến từ đâu.

## 5. Git

### Nhánh
| Nhánh | Mục đích |
|---|---|
| `main` | Bản demo ổn định. Chỉ Nam merge từ `develop` |
| `develop` | Nhánh tích hợp. Mọi PR vào đây |
| `feature/<MÃ-TASK>-<tên-ngắn>` | Mỗi task một nhánh, ví dụ `feature/APP-02-table-map`, `feature/WEB-03-realtime` |

### Commit
Dạng `<loại>(<MÃ-TASK>): <mô tả ngắn tiếng Việt>`:
```
feat(APP-02): sơ đồ bàn theo tầng
fix(WEB-03): toast hiện 2 lần
docs(BE-02): API contract
chore(COM-01): khởi tạo repo
```
Loại: `feat` (tính năng), `fix` (sửa lỗi), `docs` (tài liệu), `chore` (cấu hình, dọn dẹp), `refactor`, `test`, `style`.

### Ranh giới thư mục
- Nam: `backend/`, `docs/`, file ở gốc repo. Thịnh: `mobile/`. Tú: `web/`.
- **Chỉ sửa thư mục của mình.** PR sửa thư mục người khác sẽ bị yêu cầu tách ra.
- Không commit `node_modules/`, `.expo/`, file build, `*.apk`, mật khẩu, `.env`.

### Lệnh thường dùng
```bash
# Bắt đầu task mới
git checkout develop
git pull
git checkout -b feature/APP-01-init

# Trong lúc làm
git add mobile/
git commit -m "feat(APP-01): khởi tạo Expo + navigation"
git push -u origin feature/APP-01-init     # lần đầu; lần sau chỉ cần git push

# Trước khi tạo PR: cập nhật develop mới nhất vào nhánh của mình
git fetch origin
git merge origin/develop
```
Sau đó lên GitHub tạo **Pull Request vào `develop`**, điền template, gắn Nam review.

## 6. Quy trình làm việc hằng ngày
1. **Sáng:** `git pull` trên `develop`, xem card của mình trên [Trello](https://trello.com/b/VQPpFWGg), kéo card sang "Đang làm".
2. **Trong ngày:** commit nhỏ, push nhánh feature thường xuyên. Có vấn đề về API thì nhắn Nam ngay, không tự đổi hợp đồng.
3. **Trước 22:00:** push code và tạo/cập nhật PR vào `develop`.
4. **Họp 15 phút buổi tối** (giờ Nam chốt): mỗi người trả lời 3 câu: hôm nay xong gì, mai làm gì, đang vướng gì.
5. **Sau họp:** Nam review và merge PR vào `develop`. Mọi người `git pull` lại `develop` trước khi làm task sau.
6. Hạn chót của task là **23:59** ngày ghi trên Trello. Trễ thì báo trong nhóm trước, đừng im lặng.

### Mốc quan trọng
- **Tối T4 02/12:** lõi demo chạy được (App gửi order → Web hiện ngay).
- **T6 04/12 23:59:** code freeze, sau đó chỉ sửa lỗi.
- **CN 06/12:** demo.

## 7. Thay đổi hợp đồng API
- Chỉ Nam được sửa `docs/API.md` và `docs/mock/`.
- Mọi thay đổi sau 30/11 đều ghi vào [`CHANGELOG-API.md`](CHANGELOG-API.md) và báo trong nhóm.
