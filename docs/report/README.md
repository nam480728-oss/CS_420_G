# Báo cáo đồ án CS_420 – Dàn ý tổng

> Mỗi người viết phần của mình thành một file trong `docs/report/`. Nam gộp bản cuối (COM-03, hạn T7 05/12). Ảnh chụp màn hình để trong `docs/report/img/`.

| Phần | Người viết | File | Trạng thái |
|---|---|---|---|
| 1. Giới thiệu, 2. Kiến trúc | Nam | file này + `../architecture/architecture.md` | ✅ Có sơ đồ |
| 3. Back-end | Nam | [`backend.md`](backend.md) | ✅ Xong |
| 4. App điện thoại | Thịnh | `app.md` | ⬜ Chưa có |
| 5. Web Thu ngân | Tú | `web.md` | ⬜ Chưa có |
| 6. Kiểm thử và demo, 7. Kết luận | Cả nhóm | file này | ⬜ Điền sau khi test LAN |

---

## Trang bìa
- Tên đề tài: **Hệ thống gọi món nhà hàng phân tán (App – Server – Web)**
- Môn: Hệ Phân Tán (CS_420) · Nhóm: Nam, Thịnh, Tú · Ngày nộp: 06/12/2026

## 1. Giới thiệu
- **Bài toán:** nhân viên phục vụ gọi món bằng điện thoại; thu ngân thấy order ngay trên máy tính và thanh toán; tất cả đồng bộ tức thì.
- **Yêu cầu đề bài:** Back-end là RESTful Web Service Java (Spring Boot) kết nối CSDL, cung cấp API chuẩn JSON; App và Web đều gọi API này; order trên App phải hiển thị đồng bộ ngay trên Web.
- **Phạm vi:** sơ đồ bàn, menu, gọi món, thêm món, thanh toán, đồng bộ realtime 2 chiều, tự kết nối lại, Docker.
- **Ngoài phạm vi:** đăng nhập, màn Bếp, CRUD quản trị, báo cáo doanh thu, in hóa đơn.
- **Phân công:**

  | Người | Phần |
  |---|---|
  | Nam | Back-end, tích hợp, Docker |
  | Thịnh | App React Native |
  | Tú | Web Thu ngân |

## 2. Kiến trúc hệ phân tán
- Sơ đồ triển khai 3 thiết bị: `../architecture/img/1-trien-khai.png`.
- Vì sao là hệ phân tán: tóm tắt từ mục 1 của `backend.md`.
- Luồng chính: App → REST → Server → MySQL → commit → WebSocket → Web (`../architecture/img/3-tuan-tu-goi-mon.png`).
- Đồng bộ 2 chiều: `../architecture/img/4-tuan-tu-thanh-toan.png`.
- Hợp đồng API, phát triển song song bằng mock: `../API.md`, `../mock/`.

## 3. Back-end (Nam)
→ Xem [`backend.md`](backend.md). Gồm: công nghệ, kiến trúc phân lớp, RESTful API, CSDL, đồng bộ realtime, xử lý tranh chấp, chịu lỗi, kiểm thử, hạn chế.

## 4. App điện thoại (Thịnh) – *chỗ trống, Thịnh viết `app.md`*
Gợi ý các mục:
- 4.1 Công nghệ: React Native (Expo), React Navigation, axios, @stomp/stompjs, AsyncStorage.
- 4.2 Các màn hình, có ảnh chụp: Chọn nhân viên, Sơ đồ bàn, Chọn món + giỏ, Chi tiết bàn.
- 4.3 Lớp gọi API: đọc khung `{success, message, errorCode, data}`, xử lý 400/409, chế độ mock.
- 4.4 Nhận realtime: subscribe 2 topic; xử lý `TABLE_STATUS_CHANGED` và `ORDER_PAID`; cờ dành riêng cho React Native.
- 4.5 Mất kết nối và kết nối lại: banner, `reconnectDelay`, gọi lại `GET /tables`.
- 4.6 Chạy trên điện thoại thật qua LAN bằng Expo Go (nhóm thống nhất không build APK).

## 5. Web Thu ngân (Tú) – *chỗ trống, Tú viết `web.md`*
Gợi ý các mục:
- 5.1 Công nghệ: HTML/CSS/JS thuần do Spring Boot phục vụ, @stomp/stompjs để sẵn trong repo.
- 5.2 Bố cục 3 vùng, có ảnh chụp: sơ đồ bàn, chi tiết order, nhật ký realtime.
- 5.3 Nhận order realtime: `ORDER_CREATED` / `ORDER_ITEMS_ADDED`, toast + âm báo.
- 5.4 Thanh toán: chọn CASH/TRANSFER, `POST /orders/{id}/pay`, xử lý `ORDER_PAID`, lỗi 409.
- 5.5 Nhật ký realtime và trạng thái kết nối; kết nối lại thì tải lại dữ liệu.

## 6. Kiểm thử và demo
- Kết quả test 3 thiết bị theo `../LAN-TEST.md`: bảng B1–B5 (Đạt/Không đạt) và bảng lỗi đã sửa.
- Ảnh chụp: App gửi order → Web hiện ngay (chụp cả 2 màn hình), nhật ký `[WS]`, ws-test.html, Swagger.
- Số liệu Back-end:
  - 65 test tự động.
  - Postman 57/57.
  - Độ trễ REST → sự kiện khoảng 142 ms.
  - Tắt/bật server: client tự kết nối lại sau khoảng 8 giây, không mất dữ liệu.
- Kịch bản demo: `../DEMO.md` (Task 7).

## 7. Kết luận
- Đã đạt: *(liệt kê theo yêu cầu đề bài)*.
- Hạn chế và hướng phát triển: tổng hợp từ mục 10 của `backend.md` và phần của App/Web.
- Bài học khi làm việc nhóm: chốt hợp đồng API sớm, mock để làm song song, PR + review, Trello.

## Phụ lục
- A. Hợp đồng API đầy đủ: `../API.md`.
- B. Hướng dẫn cài đặt và chạy: `../../README.md`.
- C. Postman collection: `../postman/CS420.postman_collection.json`.
