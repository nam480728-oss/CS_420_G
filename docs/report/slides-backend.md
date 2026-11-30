# Slide 3–5 – Phần của Nam (COM-04)

> Đánh số theo card COM-04 trên Trello: Slide 3–4 Kiến trúc và công nghệ, Slide 5 RESTful API và JSON. Mỗi slide tối đa 5 ý, chữ to, ít chữ. Phần "Lời nói" là ghi chú người nói, không đưa lên slide. Mỗi slide khoảng 45–60 giây.
>
> Theme chung: màu chính `#C2410C`, nền `#F9FAFB`, font *Be Vietnam Pro*.

---

## Slide 3 – Kiến trúc hệ phân tán

**Hình:** [`../architecture/img/1-trien-khai.png`](../architecture/img/1-trien-khai.png) (chiếm khoảng 60% slide)

**Nội dung:**
- 3 thiết bị độc lập: 📱 App nhân viên · 💻 Web Thu ngân · 🖥️ Server Java + MySQL
- Giao tiếp **chỉ qua mạng**: HTTP/JSON (REST) và WebSocket (STOMP)
- **Server là nguồn dữ liệu đúng duy nhất**, client chỉ hiển thị
- Client **ghi qua REST**, server **đẩy thay đổi qua WebSocket**
- Phát sự kiện **sau khi commit**, nên client nhận được là dữ liệu đã nằm trong DB

**Lời nói:**
> "Hệ thống gồm ba thành phần chạy trên ba thiết bị khác nhau, không chia sẻ bộ nhớ, chỉ nói chuyện với nhau qua Wi-Fi. Mọi lệnh ghi như gọi món hay thanh toán đều đi qua REST tới server. Server lưu vào MySQL trong một transaction, và ngay sau khi commit thì đẩy sự kiện qua WebSocket tới tất cả client. Nhờ vậy App và Web luôn thấy cùng một trạng thái, và không bao giờ nhận thông báo về dữ liệu chưa được lưu."

---

## Slide 4 – Công nghệ

**Hình gợi ý:** bảng 2 cột (lớp → công nghệ), hoặc lưới logo Java, Spring, MySQL, Docker, React Native, STOMP. Có thể đặt nhỏ `../architecture/img/2-phan-lop.png` ở góc.

**Nội dung:**
- **Back-end:** Java 17 · Spring Boot 3 (Web, Data JPA, Validation, WebSocket)
- **CSDL:** MySQL 8 (InnoDB, utf8mb4) với transaction và khóa dòng
- **Realtime:** WebSocket + STOMP, 2 topic `/topic/orders`, `/topic/tables`
- **Client:** React Native (Expo) · HTML/CSS/JS · `@stomp/stompjs`
- **Triển khai và kiểm thử:** Docker Compose · Swagger · Postman · 62 test tự động

**Lời nói:**
> "Back-end viết bằng Java Spring Boot đúng yêu cầu đề bài, chia lớp controller, service, repository, và entity không bao giờ trả thẳng ra ngoài. MySQL lo transaction và khóa dòng, để hai nhân viên mở cùng một bàn thì người sau nhận lỗi 409. Realtime dùng WebSocket với giao thức STOMP. Cả server và database đóng gói bằng Docker Compose nên chạy bằng một lệnh, và tắt/bật được để demo khả năng chịu lỗi."

---

## Slide 5 – RESTful API và JSON

**Hình gợi ý:** bên trái là bảng 8 API, bên phải là khung JSON mẫu. Hoặc ảnh chụp Swagger UI.

**Nội dung:**
- **8 API theo tài nguyên:** `GET /tables` · `GET /menu-items` · `POST /orders` · `POST /orders/{id}/items` · `POST /orders/{id}/pay` …
- **Đúng phương thức và mã HTTP:** GET đọc, POST ghi · 200 / **201** / 400 / 404 / **409** / 500
- **Một khung JSON cho mọi response:** `{ success, message, errorCode, data }`
- **Mã lỗi nghiệp vụ rõ ràng:** `TABLE_OCCUPIED`, `MENU_ITEM_UNAVAILABLE`, `ORDER_ALREADY_PAID`…
- **Hợp đồng API và mock JSON chốt từ ngày 1:** App và Web làm song song, contract test bảo đảm khớp 100%

Khung JSON nên đặt trên slide:
```json
{ "success": false,
  "message": "Bàn 05 đang có khách",
  "errorCode": "TABLE_OCCUPIED",
  "data": null }
```

**Lời nói:**
> "API thiết kế theo chuẩn RESTful: URL là tài nguyên, dùng đúng GET và POST, trả mã HTTP chuẩn, và server không lưu phiên. Mọi response, kể cả lỗi, có cùng một khung JSON. Client chỉ cần xem errorCode để xử lý, còn message tiếng Việt thì hiển thị thẳng cho người dùng. Ngay ngày đầu, nhóm chốt hợp đồng API cùng file JSON mẫu, nên App và Web code song song với dữ liệu giả. Back-end có test so khớp tuyệt đối JSON thật với file mẫu, nên khi chuyển sang API thật thì giao diện không bị vỡ."

---

## Ghi chú cho người làm slide tổng
- Slide 1–2 (bài toán, yêu cầu), slide 6 (Thịnh: realtime trên App), slide 7 (Tú: Web Thu ngân), slide 8 (demo, kết luận): theo card COM-04.
- Ảnh sơ đồ có sẵn trong `docs/architecture/img/`. Ảnh chụp App và Web lấy từ buổi test LAN.
- Slide 8 có thể dùng bảng "Hạn chế và hướng phát triển" ở mục 10 của `docs/report/backend.md`.
