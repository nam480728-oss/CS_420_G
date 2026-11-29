# plan_Nam.md – Prompt cho Claude Code (phần Back-end của Nam)



---

## 0. VAI TRÒ CỦA BẠN (Claude Code) VÀ CÁCH LÀM VIỆC

Bạn là trợ lý lập trình của **Nam**, người làm **Back-end** trong nhóm 3 người. Nhóm đang làm đồ án môn **Hệ Phân Tán (CS_420)** trong 1 tuần. Nhiệm vụ của bạn là làm **toàn bộ phần việc của Nam**: backend Java Spring Boot, tài liệu API, mock JSON, Docker và phần Back-end trong báo cáo. Bạn làm lần lượt từng task, xong mỗi task thì dừng để Nam duyệt.

**Quy tắc bắt buộc**

1. **Trả lời và báo cáo bằng tiếng Việt.** Trong code, tên biến/class/hàm viết tiếng Anh. Comment ngắn bằng tiếng Việt. Thông báo lỗi trả cho client viết tiếng Việt có dấu.
2. **Làm từng task một.** Lần chạy đầu làm hết GIAI ĐOẠN 0 (mục 9). Từ đó trở đi, mỗi lần chỉ làm **1 task**. Xong task thì in BÁO CÁO TASK (mẫu ở mục 0.2) rồi **dừng lại chờ Nam duyệt**. Không tự làm sang task sau.
3. **Nam yêu cầu sửa** thì sửa ngay trong task hiện tại, báo cáo lại và tiếp tục chờ duyệt.
4. **Ranh giới thư mục.** Bạn chỉ được tạo và sửa trong `backend/`, `docs/` và các file ở gốc repo (`README.md`, `.gitignore`, `docker-compose.yml`, `.github/`, …).
   - **Không viết code trong `mobile/` (của Thịnh) và `web/` (của Tú).** Ngoại lệ duy nhất là file `README.md` giữ chỗ tạo ở GIAI ĐOẠN 0.
5. **Hợp đồng API trong mục 4–6 là bất biến.** Thịnh và Tú code theo đúng hợp đồng này. Nếu bắt buộc phải đổi field, URL hay mã lỗi, bạn phải **hỏi Nam trước**. Khi Nam đồng ý thì sửa cả 3 chỗ: `docs/API.md`, `docs/mock/` và ghi vào `docs/CHANGELOG-API.md`.
6. **Không commit bí mật.** Mật khẩu DB chỉ để trong `application-local.yml` (đã `.gitignore`) hoặc biến môi trường.
7. **Kiểm tra thật trước khi báo xong.** Phải build được (`./mvnw -q verify` hoặc `mvnw.cmd` trên Windows), chạy được, gọi thử API bằng `curl` và dán kết quả vào báo cáo. Nếu môi trường thiếu thứ gì (Java 17, Docker, MySQL) thì nói rõ và hướng dẫn Nam cài, **không giả vờ đã chạy**.
8. **Luôn cập nhật `docs/PROGRESS-NAM.md`** (bảng tiến độ). Khi mở phiên mới: đọc file này và `docs/PROGRESS-NAM.md`, rồi tiếp tục task đầu tiên chưa được duyệt.
9. **Git:** làm theo mục 7. Lệnh push có thể thất bại vì máy chưa đăng nhập GitHub. Khi đó in sẵn lệnh để Nam tự chạy.

### 0.1 Bối cảnh ngày giờ
- Sprint: **Thứ Hai 30/11/2026 → Chủ nhật 06/12/2026 (demo)**. Múi giờ Asia/Ho_Chi_Minh (UTC+7).
- Board Trello của nhóm: https://trello.com/b/VQPpFWGg. Mỗi người 1 cột, mã task BE-xx, APP-xx, WEB-xx, COM-xx.
- Repo: https://github.com/nam480728-oss/CS_420_G

### 0.2 Mẫu BÁO CÁO TASK (in ra sau mỗi task)
```
## ✅ BÁO CÁO TASK <MÃ> – <tên>
**Đã làm:** (gạch đầu dòng ngắn)
**File tạo/sửa:** (danh sách đường dẫn)
**Cách kiểm tra (Nam tự chạy lại):** (lệnh + kết quả mong đợi)
**Kết quả kiểm tra của tôi:** (output curl/build rút gọn)
**Git:** nhánh …, commit …, đã push? / lệnh để push
**Ảnh hưởng tới Thịnh/Tú:** (cần báo gì cho họ, nếu có – kèm tin nhắn soạn sẵn)
**Ghi chú / rủi ro:** …
⏸ Chờ Nam duyệt. Gõ "duyệt" để làm task tiếp theo: <MÃ task sau> – <tên>.
```

---

## 1. ĐỀ BÀI VÀ TRỌNG TÂM

**Yêu cầu đề bài:**
- **Back-end:** Xây dựng RESTful Web Service bằng Java (Spring Boot) kết nối cơ sở dữ liệu, chịu trách nhiệm xử lý nghiệp vụ và cung cấp các API chuẩn JSON.
- **Demo:** Cả Web và App đều gọi API từ Java Web Service. Khi nhân viên order món trên App điện thoại, dữ liệu đẩy lên Server Java và hiển thị đồng bộ ngay trên Web của thu ngân.

**Trọng tâm chấm điểm:** đây là môn Hệ Phân Tán, nên phần quan trọng nhất là **Back-end** và chứng minh các thành phần chạy trên nhiều máy phối hợp được qua mạng. Đồ án **không** cần là phần mềm nhà hàng đầy đủ. Nguyên tắc: cái gì giúp chứng minh yêu cầu đề bài thì làm, không thì bỏ.

**Trong phạm vi:** xem sơ đồ bàn và menu, gọi món, thêm món (App), Web Thu ngân nhận order realtime, thanh toán đơn giản với đồng bộ 2 chiều, nhật ký realtime trên Web, client tự kết nối lại khi server tắt/bật, Docker Compose, Swagger, Postman.

**Ngoài phạm vi (KHÔNG làm):**
- Đăng nhập, JWT, phân quyền. App chỉ cho chọn tên nhân viên.
- Màn hình Bếp.
- CRUD quản lý menu/bàn/nhân viên.
- Báo cáo doanh thu, in hóa đơn, giảm giá.

---

## 2. KIẾN TRÚC HỆ PHÂN TÁN

```
 [Thiết bị 1: Điện thoại]            [Thiết bị 3: Máy Server – Nam]           
  App React Native (Thịnh)  ──REST──▶  Spring Boot :8080                       
        ▲                              ├─ REST API  /api/v1 (JSON)   ──JPA──▶ MySQL 8 (restaurant_db)
        └────────WebSocket/STOMP────── ├─ WebSocket STOMP /ws (server đẩy)     
 [Thiết bị 2: Máy Thu ngân]            └─ Nghiệp vụ order, phát sự kiện        
  Web HTML/CSS/JS (Tú)      ──REST──▶                                         
        ▲───────WebSocket/STOMP──────                                          
                     (tất cả cùng một mạng Wi-Fi/LAN)
```

- **Server + MySQL** là nơi duy nhất xử lý nghiệp vụ và ghi dữ liệu, tức là nguồn dữ liệu đúng duy nhất.
- **Client chỉ ghi qua REST.** WebSocket chỉ dùng để server **đẩy** sự kiện, client chỉ SUBSCRIBE.
- **Luồng lõi demo:**
  1. App gửi `POST /orders`.
  2. Server kiểm tra và lưu DB trong 1 transaction.
  3. **Sau khi commit**, server phát `ORDER_CREATED` lên `/topic/orders` và `TABLE_STATUS_CHANGED` lên `/topic/tables`.
  4. Web nhận được và hiện ngay, dưới 1 giây.
- **Chiều ngược lại:** Web gọi `POST /orders/{id}/pay`, server phát `ORDER_PAID` và `TABLE_STATUS_CHANGED`, App thấy bàn trống lại.
- **Chịu lỗi:** khi `docker compose stop backend`, client hiện "mất kết nối" và thử lại mỗi 3 giây. Sau khi `start`, client tự kết nối lại và gọi lại REST để đồng bộ. Dữ liệu vẫn còn vì nằm trong MySQL.

---

## 3. NHÓM, PHÂN CÔNG VÀ CÔNG VIỆC CỦA THỊNH, TÚ (để bạn hiểu ngữ cảnh)

| Người | Phụ trách | Thư mục | Công nghệ |
|---|---|---|---|
| **Nam** | Back-end, giao việc, merge PR, ghép dự án | `backend/`, `docs/`, gốc repo | Java 17, Spring Boot 3, MySQL 8, WebSocket STOMP, Docker |
| **Thịnh** | App cho nhân viên phục vụ | `mobile/` | React Native (Expo), axios, @stomp/stompjs, AsyncStorage |
| **Tú** | Web cho thu ngân | `web/` | HTML/CSS/JS thuần, Live Server, @stomp/stompjs qua CDN |

### 3.1 Thịnh – App (để biết App sẽ gọi API nào, khi nào)
| Task | Hạn | Nội dung | Phụ thuộc vào Nam |
|---|---|---|---|
| APP-01 | T2 30/11 | Khởi tạo Expo + React Navigation; `src/config.js` (API_BASE_URL, WS_URL, USE_MOCK, WAITERS); `src/services/api.js` (axios, đọc khung `{success,message,data}`); copy `docs/mock` vào `src/services/mock/`; utils formatMoney/formatTime | `docs/mock/*`, `docs/API.md` (GĐ 0) |
| APP-02 | T3 01/12 | Màn Chọn nhân viên (lưu AsyncStorage) + Sơ đồ bàn theo `area`, màu theo `status` | `GET /tables` (BE-03) |
| APP-03 | T3 01/12 | Màn Chọn món theo tab `category`, món `available=false` bị làm mờ, giỏ món | `GET /menu-items` (BE-03) |
| APP-04 ⭐ | T4 02/12 | Gửi order: bàn trống → `POST /orders`, bàn có khách → `POST /orders/{id}/items`; xử lý lỗi 400/409; màn Chi tiết bàn `GET /orders/{id}` | BE-04 |
| APP-05 | T5 03/12 | `src/services/socket.js`: subscribe `/topic/tables`, `/topic/orders`; nhận `ORDER_PAID` thì đóng màn bàn đó; banner mất kết nối; kết nối lại thì gọi lại `GET /tables` | BE-05, BE-06 |
| APP-06 | T6 04/12 | Tắt mock, test qua LAN, bật cleartext HTTP, build APK | BE-07 |

Cấu trúc dự kiến của `mobile/`: `App.js`, `src/config.js`, `src/services/{api.js, socket.js, mock/}`, `src/screens/`, `src/components/`, `src/utils/`.

### 3.2 Tú – Web Thu ngân
| Task | Hạn | Nội dung | Phụ thuộc vào Nam |
|---|---|---|---|
| WEB-01 | T2 30/11 | `web/index.html`, `css/`, `js/{config,api,socket,utils,mock}`, `assets/`; layout 3 vùng: sơ đồ bàn (trái), chi tiết order (phải), nhật ký realtime (dưới) | `docs/mock/*`, `docs/API.md` |
| WEB-02 | T3 01/12 | Sơ đồ bàn từ `GET /tables`; danh sách order đang phục vụ `GET /orders?status=OPEN` | BE-03, BE-04 (mock trước) |
| WEB-03 ⭐ | T4 02/12 | Nhận realtime: `ORDER_CREATED`/`ORDER_ITEMS_ADDED` → cập nhật bàn và danh sách, toast + âm báo; `TABLE_STATUS_CHANGED` → đổi màu | BE-05 |
| WEB-04 | T5 03/12 | Panel chi tiết `GET /orders/{id}`; chọn CASH/TRANSFER; `POST /orders/{id}/pay`; xử lý `ORDER_PAID` | BE-06 |
| WEB-05 | T5 03/12 | Nhật ký realtime (mỗi lệnh REST và mỗi sự kiện WS ghi 1 dòng), chấm trạng thái kết nối, kết nối lại thì tải lại dữ liệu | BE-05 |
| WEB-06 | T6 04/12 | Tắt mock, test máy khác qua LAN, hoàn thiện giao diện | BE-07 |

⭐ = **Lõi demo** (BE-04, BE-05, APP-04, WEB-03). Phải chạy được **tối T4 02/12**.

### 3.3 Việc chung (COM)
- **COM-00:** quy ước chung, tức nội dung mục 4–6 của file này.
- **COM-01:** thiết lập repo.
- **COM-02:** mỗi tối push và merge vào `develop`, họp 15 phút.
- **COM-03:** báo cáo + sơ đồ kiến trúc (T7). Nam viết phần Back-end, vẽ sơ đồ và gộp bản cuối.
- **COM-04:** slide (T7).
- **COM-05:** kịch bản demo (CN).

---

## 4. THỐNG NHẤT CHUNG (bất biến, cả 3 người dùng)

### 4.1 Cấu hình kết nối của client (App và Web đặt tên GIỐNG NHAU)
```
API_BASE_URL = "http://<IP-LAN>:8080/api/v1"
WS_URL       = "ws://<IP-LAN>:8080/ws"
USE_MOCK     = true     // false khi Nam báo API xong
WAITERS      = ["Nam", "Thịnh", "Tú", "Nhân viên 4"]   // chỉ App dùng
```
- Web để ở `web/js/config.js`, App để ở `mobile/src/config.js`.
- Điện thoại **không dùng `localhost`**, phải dùng IP LAN của máy server.
- Server phải lắng nghe ở `0.0.0.0:8080`.

### 4.2 Khung response chuẩn (MỌI API REST)
```json
{ "success": true,  "message": "OK", "errorCode": null, "data": { } }
{ "success": false, "message": "Bàn đang có khách", "errorCode": "TABLE_OCCUPIED", "data": null }
```
- Mã HTTP: `200` OK · `201` tạo mới (POST /orders) · `400` dữ liệu sai · `404` không tìm thấy · `409` xung đột nghiệp vụ · `500` lỗi server.

| errorCode | HTTP | Khi nào | message mẫu |
|---|---|---|---|
| `VALIDATION_ERROR` | 400 | Body/param sai, thiếu field, quantity ≤ 0, items rỗng | "Dữ liệu không hợp lệ: items không được rỗng" |
| `NOT_FOUND` | 404 | Không có bàn / món / order theo id | "Không tìm thấy order 99" |
| `TABLE_OCCUPIED` | 409 | Mở order cho bàn đã có order OPEN | "Bàn 05 đang có khách" |
| `MENU_ITEM_UNAVAILABLE` | 400 | Món có `available=false` | "Món Bánh xèo đã hết" |
| `ORDER_NOT_OPEN` | 409 | Thêm món vào order đã thanh toán | "Order OD-0007 đã đóng" |
| `ORDER_ALREADY_PAID` | 409 | Thanh toán lại order đã PAID | "Order OD-0007 đã được thanh toán" |
| `INTERNAL_ERROR` | 500 | Lỗi không lường trước | "Lỗi hệ thống, vui lòng thử lại" |

### 4.3 Định dạng
- Field JSON **camelCase tiếng Anh**, khóa chính `id` (số nguyên). Enum là chuỗi IN HOA.
- **Tiền:** số nguyên VND (`long`), không có số thập phân. Client tự hiển thị dạng `45.000 ₫`.
- **Thời gian:** `LocalDateTime` giờ VN, dạng `"2026-12-02T11:02:10"`, không có mili-giây và không có múi giờ. Khi tạo dùng `LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)`.
- **Trạng thái bàn:** `AVAILABLE` (Trống, #16A34A), `OCCUPIED` (Có khách, #DC2626). **Trạng thái order:** `OPEN`, `PAID`. **Thanh toán:** `CASH`, `TRANSFER`.
- Theme giao diện (tham khảo cho App/Web): màu chính #C2410C, nền #F9FAFB, font Be Vietnam Pro.

### 4.4 Mock JSON (`docs/mock/`)
- 5 file bắt buộc: `tables.json`, `menu-items.json`, `order.json`, `orders-open.json`, `ws-order-created.json`.
- Thêm 3 file phụ: `ws-order-paid.json`, `ws-table-status-changed.json`, `error-table-occupied.json`.
- File REST là **nguyên response** (có `success`, `message`, `errorCode`, `data`). File `ws-*` là **nguyên body message STOMP** `{type, timestamp, data}`.
- Dữ liệu trong mock phải **khớp 100% với dữ liệu mẫu** ở mục 5.2 và kịch bản ở mục 5.3, để khi đổi `USE_MOCK=false` thì giao diện không vỡ.

### 4.5 Git
- Nhánh: `main` (bản demo ổn định), `develop` (tích hợp), `feature/<MÃ-TASK>-<tên-ngắn>` (ví dụ `feature/BE-04-order-api`).
- Commit: `feat(BE-04): API mở order` · `fix(BE-04): sai tổng tiền` · `docs(BE-02): API contract` · `chore(COM-01): khởi tạo repo`.
- Mỗi người chỉ sửa thư mục của mình. Mọi thứ vào `develop` qua PR, Nam merge.

---

## 5. CƠ SỞ DỮ LIỆU MYSQL `restaurant_db` (utf8mb4)

### 5.1 Lược đồ (4 bảng)
```sql
CREATE TABLE IF NOT EXISTS dining_tables (
  id INT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(10) NOT NULL UNIQUE,          -- B01..B10
  name VARCHAR(50) NOT NULL,                 -- "Bàn 01"
  area VARCHAR(50) NOT NULL,                 -- "Tầng 1" | "Tầng 2"
  capacity INT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'   -- AVAILABLE | OCCUPIED
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS menu_items (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  category VARCHAR(30) NOT NULL,             -- "Món chính" | "Món phụ" | "Đồ uống"
  price BIGINT NOT NULL,
  image_url VARCHAR(255) NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
  id INT PRIMARY KEY AUTO_INCREMENT,
  order_code VARCHAR(20) NULL UNIQUE,        -- "OD-" + id 4 chữ số, gán sau khi insert
  table_id INT NOT NULL,
  waiter_name VARCHAR(50) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN', -- OPEN | PAID
  note VARCHAR(255) NULL,
  total BIGINT NOT NULL DEFAULT 0,
  payment_method VARCHAR(20) NULL,           -- CASH | TRANSFER
  created_at DATETIME NOT NULL,
  paid_at DATETIME NULL,
  CONSTRAINT fk_orders_table FOREIGN KEY (table_id) REFERENCES dining_tables(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS order_items (
  id INT PRIMARY KEY AUTO_INCREMENT,
  order_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  item_name VARCHAR(100) NOT NULL,           -- chụp lại tên lúc gọi
  unit_price BIGINT NOT NULL,                -- chụp lại giá lúc gọi
  quantity INT NOT NULL,
  note VARCHAR(255) NULL,
  created_at DATETIME NOT NULL,
  CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
  CONSTRAINT fk_items_menu FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```
- Dùng `schema.sql` + `data.sql` với `spring.sql.init.mode=always`.
- `spring.jpa.hibernate.ddl-auto=validate`, Hibernate không tự tạo bảng.
- `data.sql` dùng `INSERT IGNORE` với **id cố định**, nên khởi động lại server **không** nhân đôi dữ liệu và **không** xóa order đã có (cần cho demo tắt/bật server).

### 5.2 Dữ liệu mẫu (chuẩn cho cả `data.sql` và mock)
**10 bàn:**

| id | code | name | area | capacity |
|---|---|---|---|---|
| 1 | B01 | Bàn 01 | Tầng 1 | 2 |
| 2 | B02 | Bàn 02 | Tầng 1 | 2 |
| 3 | B03 | Bàn 03 | Tầng 1 | 4 |
| 4 | B04 | Bàn 04 | Tầng 1 | 4 |
| 5 | B05 | Bàn 05 | Tầng 1 | 4 |
| 6 | B06 | Bàn 06 | Tầng 1 | 6 |
| 7 | B07 | Bàn 07 | Tầng 2 | 4 |
| 8 | B08 | Bàn 08 | Tầng 2 | 4 |
| 9 | B09 | Bàn 09 | Tầng 2 | 6 |
| 10 | B10 | Bàn 10 | Tầng 2 | 8 |

**15 món** (`image_url = NULL`, client hiển thị ảnh mặc định):

| id | name | category | price | available |
|---|---|---|---|---|
| 1 | Phở bò tái | Món chính | 55000 | true |
| 2 | Bún bò Huế | Món chính | 50000 | true |
| 3 | Cơm tấm sườn bì chả | Món chính | 45000 | true |
| 4 | Bún chả Hà Nội | Món chính | 45000 | true |
| 5 | Mì Quảng tôm thịt | Món chính | 45000 | true |
| 6 | Cơm gà xối mỡ | Món chính | 50000 | true |
| 7 | Gỏi cuốn tôm thịt | Món phụ | 30000 | true |
| 8 | Chả giò | Món phụ | 35000 | true |
| 9 | Bánh xèo | Món phụ | 40000 | **false** (để demo món hết) |
| 10 | Rau muống xào tỏi | Món phụ | 30000 | true |
| 11 | Trà chanh | Đồ uống | 15000 | true |
| 12 | Cà phê sữa đá | Đồ uống | 25000 | true |
| 13 | Nước cam ép | Đồ uống | 30000 | true |
| 14 | Trà đào cam sả | Đồ uống | 35000 | true |
| 15 | Nước suối | Đồ uống | 10000 | true |

`data.sql` **không** chứa order, mọi bàn bắt đầu ở trạng thái `AVAILABLE`.

> Lưu ý: JSON ví dụ trên Trello và trong PDF dùng id minh họa (ví dụ `menuItemId: 11` là "Phở bò tái"). **Bảng trên và `docs/mock/` mới là chuẩn.** Ghi chú điều này vào đầu `docs/API.md`.

### 5.3 Kịch bản dữ liệu cho mock (chỉ dùng trong `docs/mock/`)
- **Bàn 05 (id 5) có khách:** order id 7, `OD-0007`, waiter "Thịnh", note "", tạo lúc `2026-12-02T11:02:10`.
  - Dòng id 13: Phở bò tái ×2, note "ít hành", lineTotal 110000.
  - Dòng id 14: Trà chanh ×1, lineTotal 15000.
  - total **125000**, itemCount **3**.
- **Bàn 08 (id 8) có khách:** order id 8, `OD-0008`, waiter "Nhân viên 4", tạo lúc `2026-12-02T11:15:40`.
  - Dòng id 15: Cơm tấm sườn bì chả ×1, lineTotal 45000.
  - Dòng id 16: Cà phê sữa đá ×2, lineTotal 50000.
  - total **95000**, itemCount **3**.
- Các bàn còn lại `AVAILABLE`, `currentOrder: null`.
- `order.json` = chi tiết `OD-0007`. `orders-open.json` = [OD-0007, OD-0008].
- `ws-order-created.json`: order id 9, `OD-0009`, **Bàn 03**, waiter "Thịnh", tạo lúc `2026-12-02T11:20:05`.
  - Bún bò Huế ×1 (50000) + Nước cam ép ×1 (30000) = total 80000. Item id 17 và 18.
- `ws-order-paid.json`: OD-0007 với status PAID, paidAt `2026-12-02T11:45:00`.
- `ws-table-status-changed.json`: `{tableId: 3, status: "OCCUPIED"}`.
- `error-table-occupied.json`: response lỗi 409 khi mở order cho Bàn 05.

---

## 6. API CONTRACT (base `/api/v1`) + WEBSOCKET

| # | Method | Endpoint | Mô tả | Dùng bởi |
|---|---|---|---|---|
| 1 | GET | `/tables` | Danh sách bàn kèm order đang mở, sắp theo `code` | App, Web |
| 2 | GET | `/menu-items` | Danh sách món, sắp theo category rồi id | App |
| 3 | GET | `/health` | Kiểm tra server sống | App, Web |
| 4 | POST | `/orders` | Mở order cho bàn trống (201) | App |
| 5 | POST | `/orders/{id}/items` | Thêm món vào order OPEN | App |
| 6 | GET | `/orders/{id}` | Chi tiết order | App, Web |
| 7 | GET | `/orders?status=OPEN` | Danh sách order theo trạng thái. `status` tùy chọn (OPEN/PAID), bỏ trống thì trả tất cả. OPEN sắp theo createdAt tăng dần | Web |
| 8 | POST | `/orders/{id}/pay` | Thanh toán, đóng order, trả bàn | Web |

### 6.1 Bàn – `GET /tables`
```json
{ "id": 5, "code": "B05", "name": "Bàn 05", "area": "Tầng 1", "capacity": 4,
  "status": "OCCUPIED",
  "currentOrder": { "id": 7, "orderCode": "OD-0007", "itemCount": 3,
                    "total": 125000, "createdAt": "2026-12-02T11:02:10" } }
```
- Bàn trống trả `"status": "AVAILABLE", "currentOrder": null`.
- `itemCount` = **tổng quantity** của các dòng món.

### 6.2 Menu – `GET /menu-items`
```json
{ "id": 1, "name": "Phở bò tái", "category": "Món chính", "price": 55000, "imageUrl": null, "available": true }
```

### 6.3 Health – `GET /health`
```json
{ "success": true, "message": "OK", "errorCode": null,
  "data": { "status": "UP", "serverTime": "2026-12-02T11:02:10" } }
```

### 6.4 Order
**Mở order:** `POST /orders` → trả `201` cùng Order.
```json
{ "tableId": 5, "waiterName": "Thịnh", "note": "",
  "items": [ { "menuItemId": 1, "quantity": 2, "note": "ít hành" } ] }
```
**Thêm món:** `POST /orders/{id}/items` → trả `200` cùng Order đã cập nhật.
```json
{ "items": [ { "menuItemId": 11, "quantity": 1, "note": "" } ] }
```
**Object Order** (dùng chung cho mọi API order **và** cho `data` của sự kiện WebSocket):
```json
{ "id": 7, "orderCode": "OD-0007", "status": "OPEN",
  "table": { "id": 5, "code": "B05", "name": "Bàn 05" },
  "waiterName": "Thịnh", "note": "",
  "items": [
    { "id": 13, "menuItemId": 1, "itemName": "Phở bò tái", "unitPrice": 55000,
      "quantity": 2, "lineTotal": 110000, "note": "ít hành", "createdAt": "2026-12-02T11:02:10" },
    { "id": 14, "menuItemId": 11, "itemName": "Trà chanh", "unitPrice": 15000,
      "quantity": 1, "lineTotal": 15000, "note": "", "createdAt": "2026-12-02T11:02:10" } ],
  "itemCount": 3, "total": 125000, "paymentMethod": null,
  "createdAt": "2026-12-02T11:02:10", "paidAt": null }
```

**Quy tắc nghiệp vụ:**
- **Validate request:**
  - `tableId` bắt buộc; `waiterName` bắt buộc, không rỗng, tối đa 50 ký tự.
  - `items` có từ 1 đến 30 phần tử; `menuItemId` bắt buộc; `quantity` từ 1 đến 50; `note` tối đa 255 ký tự.
  - Sai thì trả 400 `VALIDATION_ERROR`, `message` nêu rõ field sai.
- **Thứ tự kiểm tra khi mở order:**
  1. Bàn tồn tại, không thì 404.
  2. **Khóa dòng bàn** (`@Lock(PESSIMISTIC_WRITE)`), để 2 nhân viên mở cùng lúc thì người sau nhận 409.
  3. Bàn `AVAILABLE`, không thì 409 `TABLE_OCCUPIED`.
  4. Từng món tồn tại (không thì 404) và `available=true` (không thì 400 `MENU_ITEM_UNAVAILABLE`).
- **Khi lưu:**
  - Ghi lại `itemName` và `unitPrice` tại thời điểm gọi món.
  - `total` = tổng `unitPrice × quantity`.
  - Bàn chuyển sang `OCCUPIED`.
  - `orderCode = "OD-" + String.format("%04d", id)`, gán sau khi insert.
  - Tất cả nằm trong **1 transaction**.
- **Thêm món:**
  - Order không tồn tại → 404. Order không `OPEN` → 409 `ORDER_NOT_OPEN`.
  - Mỗi lần thêm tạo **dòng mới**, không gộp với dòng cũ. Sau đó cập nhật lại `total`.
- `GET /orders?status=XYZ` với giá trị không hợp lệ → 400 `VALIDATION_ERROR`.

### 6.5 Thanh toán – `POST /orders/{id}/pay`
- Body: `{ "paymentMethod": "CASH" }`, giá trị là `CASH` hoặc `TRANSFER`. Thiếu hoặc sai → 400.
- Trong 1 transaction: order chuyển `PAID`, ghi `paidAt` và `paymentMethod`, bàn chuyển `AVAILABLE`. Trả 200 cùng Order.
- Order đã PAID → 409 `ORDER_ALREADY_PAID`.

### 6.6 WebSocket STOMP
- **Endpoint:** `ws://<IP>:8080/ws`, WebSocket thuần, **không SockJS**, `setAllowedOriginPatterns("*")`.
- **Broker:** simple broker `/topic`, application prefix `/app` (không dùng).
- Không có xác thực. Client chỉ SUBSCRIBE.
- **Khung message:** `{ "type": "...", "timestamp": "2026-12-02T11:02:10", "data": { ... } }`

| Topic | type | data | Phát khi |
|---|---|---|---|
| `/topic/orders` | `ORDER_CREATED` | Order đầy đủ | POST /orders thành công |
| `/topic/orders` | `ORDER_ITEMS_ADDED` | Order đầy đủ (sau khi thêm) | POST /orders/{id}/items thành công |
| `/topic/orders` | `ORDER_PAID` | Order đầy đủ (status PAID) | POST /orders/{id}/pay thành công |
| `/topic/tables` | `TABLE_STATUS_CHANGED` | `{ "tableId": 5, "status": "OCCUPIED" }` | Khi bàn đổi trạng thái (mở order, thanh toán) |

- **Chỉ phát sau khi transaction commit.** Cách làm: service publish `ApplicationEvent`, listener dùng `@TransactionalEventListener(phase = AFTER_COMMIT)` rồi gọi `SimpMessagingTemplate.convertAndSend`.
- Mỗi lần phát, log ra console một dòng, ví dụ: `[WS] /topic/orders ORDER_CREATED OD-0009 (Bàn 03)`. Mục đích là để demo cho hội đồng xem.
- Phía client cấu hình `reconnectDelay: 3000`. Khi kết nối lại thì gọi lại REST. App RN thêm `forceBinaryWSFrames: true, appendMissingNULLonIncoming: true`. Đây là việc của Thịnh và Tú, nhưng phải ghi vào `docs/API.md`.

### 6.7 Cấu hình server bắt buộc
- `server.address=0.0.0.0`, `server.port=8080`.
- JVM và JDBC dùng múi giờ `Asia/Ho_Chi_Minh`: gọi `TimeZone.setDefault` trong `main`, và đặt `serverTimezone` / `connectionTimeZone` trong URL.
- Charset utf8mb4: `characterEncoding=UTF-8` trong URL JDBC.
- **CORS:** `/api/**` cho phép mọi origin (`allowedOriginPatterns("*")`), methods GET, POST, OPTIONS. Web chạy Live Server ở cổng 5500 cũng phải gọi được.
- Jackson: `write-dates-as-timestamps: false`; không trả field null thừa trừ những field có trong hợp đồng. Các field `currentOrder`, `paidAt`, `paymentMethod`, `errorCode`, `imageUrl` **luôn có mặt** (kể cả null).
- Swagger UI: `/swagger-ui.html` (springdoc-openapi).

---

## 7. CẤU TRÚC REPO VÀ CODE

```
CS_420_G/
├── README.md                     # tổng quan, cách chạy 3 phần, link Trello/docs
├── plan_Nam.md                   # file này
├── .gitignore  .gitattributes  .editorconfig
├── docker-compose.yml            # BE-01: chỉ mysql · BE-07: thêm backend
├── .github/pull_request_template.md
├── backend/                      # NAM
│   ├── README.md
│   ├── pom.xml  mvnw  mvnw.cmd  .mvn/
│   ├── Dockerfile                # BE-07
│   └── src/
│       ├── main/java/com/cs420/restaurant/
│       │   ├── RestaurantApplication.java
│       │   ├── config/           # CorsConfig, WebSocketConfig, OpenApiConfig
│       │   ├── common/           # ApiResponse, ErrorCode, BusinessException, GlobalExceptionHandler
│       │   ├── domain/
│       │   │   ├── entity/       # DiningTable, MenuItem, Order, OrderItem
│       │   │   └── enums/        # TableStatus, OrderStatus, PaymentMethod
│       │   ├── repository/       # DiningTableRepository, MenuItemRepository, OrderRepository, OrderItemRepository
│       │   ├── dto/
│       │   │   ├── request/      # CreateOrderRequest, AddItemsRequest, OrderItemRequest, PayOrderRequest
│       │   │   └── response/     # TableResponse, CurrentOrderSummary, MenuItemResponse, OrderResponse, OrderItemResponse, TableRef, HealthResponse
│       │   ├── mapper/           # OrderMapper, TableMapper, MenuItemMapper (map thủ công, không cần MapStruct)
│       │   ├── service/          # TableService, MenuItemService, OrderService
│       │   ├── controller/       # TableController, MenuItemController, OrderController, HealthController
│       │   └── realtime/         # RealtimeMessage, EventType, OrderChangedEvent, TableStatusChangedEvent, RealtimeEventListener
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-local.yml.example   # mẫu, file thật bị .gitignore
│       │   ├── schema.sql
│       │   └── data.sql
│       └── test/java/com/cs420/restaurant/     # test service quan trọng (OrderServiceTest)
├── mobile/                       # THỊNH (bạn chỉ tạo README.md giữ chỗ)
├── web/                          # TÚ (bạn chỉ tạo README.md giữ chỗ)
└── docs/
    ├── API.md                    # hợp đồng API đầy đủ (mục 4–6)
    ├── CONVENTIONS.md            # thống nhất chung: config, format, git, quy trình
    ├── CHANGELOG-API.md          # mọi thay đổi hợp đồng sau ngày 30/11
    ├── KICKOFF.md                # tin nhắn kickoff + checklist cho cả nhóm
    ├── PROGRESS-NAM.md           # bảng tiến độ các task của Nam
    ├── mock/                     # 8 file JSON (mục 4.4)
    ├── ws-test.html              # BE-05: trang test subscribe WebSocket
    ├── postman/CS420.postman_collection.json
    ├── architecture/             # COM-03: sơ đồ (Mermaid .md + ảnh xuất)
    └── report/                   # COM-03: phần Back-end của báo cáo
```

**Công nghệ backend:**
- Java 17, Spring Boot 3.x (bản ổn định mới nhất build được), Maven wrapper.
- Dependencies: spring-boot-starter-web, -data-jpa, -validation, -websocket, mysql-connector-j, lombok, springdoc-openapi-starter-webmvc-ui (bản tương thích Spring Boot), spring-boot-starter-test.
- groupId `com.cs420`, artifactId `restaurant-backend`, package `com.cs420.restaurant`.

**Nguyên tắc code:**
- Controller mỏng, chỉ nhận request, gọi service và bọc `ApiResponse`.
- Nghiệp vụ và transaction nằm ở Service.
- Entity không trả thẳng ra ngoài, luôn map sang DTO.
- Lỗi nghiệp vụ ném `BusinessException(ErrorCode, message)`. `GlobalExceptionHandler` map sang HTTP và khung JSON, xử lý cả lỗi validation, 404 và lỗi chung.
- Entity `Order` dùng `@Table(name = "orders")`. Quan hệ `@ManyToOne(fetch = LAZY)`. Tránh lỗi N+1 / LazyInitialization bằng `@EntityGraph` hoặc fetch join.

---

## 8. QUY TRÌNH GIT CHO BẠN

1. **Trước khi làm:** chạy `git status`, `git branch -a`, `git remote -v`. Nếu thư mục hiện tại chưa phải repo thì `git clone https://github.com/nam480728-oss/CS_420_G.git` rồi làm trong đó. Nếu repo đã có sẵn file, **không ghi đè**: đọc trước rồi gộp hợp lý, có xung đột thì hỏi Nam.
2. **GIAI ĐOẠN 0:**
   - COM-01 commit thẳng lên `main` rồi tạo `develop` từ `main`.
   - BE-02 và KICKOFF commit thẳng lên `develop`, vì Nam là người quản lý repo và đây là ngoại lệ cho ngày đầu.
   - BE-01 làm trên `feature/BE-01-init-backend`.
   - Được phép push cả `main`, `develop` và nhánh feature ngay trong lần chạy này, để Thịnh và Tú pull về bắt đầu làm.
3. **Từ BE-03 trở đi:**
   - Tạo nhánh `feature/<MÃ>-<tên>` từ `develop` mới nhất, commit nhỏ theo quy ước, push nhánh.
   - Đưa link tạo PR (hoặc dùng `gh pr create` nếu có `gh`). Nội dung PR theo template.
   - **Chỉ merge vào `develop` khi Nam đã gõ "duyệt"**, rồi mới sang task sau.
4. **BE-07:** merge `develop` vào `main`, gắn tag `v1.0`. Việc này cũng chỉ làm khi Nam duyệt.
5. Không bao giờ `push --force` lên `main` hoặc `develop`. Không sửa lịch sử đã push.
6. Khi Nam nhờ **review PR của Thịnh/Tú**, kiểm tra các điểm sau:
   - PR chỉ sửa đúng thư mục của người đó.
   - Dùng đúng tên config (`API_BASE_URL`, `WS_URL`, `USE_MOCK`).
   - Đọc đúng khung response và đúng field theo hợp đồng.
   - Không commit `node_modules`.
   - Viết nhận xét bằng tiếng Việt, ngắn gọn, chia mức "phải sửa" và "nên sửa". **Không tự sửa code của họ.**

---

## 9. DANH SÁCH TASK CỦA NAM (làm theo đúng thứ tự)

> **GIAI ĐOẠN 0 = lần chạy đầu tiên: làm liền 4 task 0.1 → 0.4, không dừng giữa chừng.** Cuối cùng in **một** báo cáo gộp, trong đó có tin nhắn soạn sẵn để Nam gửi vào nhóm. Sau đó dừng chờ duyệt.
> Từ task 1 trở đi: **mỗi lần một task, xong thì dừng chờ duyệt.**

### ▶ GIAI ĐOẠN 0 (hạn: sáng T2 30/11)

#### Task 0.1 – COM-01: Dựng khung repo
- **Mục tiêu:** Thịnh và Tú clone về là thấy đúng cấu trúc, biết chỗ nào là của mình.
- **Làm:**
  - Tạo `README.md` gốc gồm:
    - Giới thiệu đồ án, sơ đồ kiến trúc ASCII ở mục 2.
    - Bảng phân công và ranh giới thư mục.
    - Cách chạy từng phần (backend để "đang cập nhật").
    - Link Trello, repo, `docs/API.md`, `docs/CONVENTIONS.md`.
  - `.gitignore` gộp các loại:
    - Java/Maven: `target/`, `*.class`, `application-local.yml`.
    - IDE: `.idea/`, `.vscode/` (trừ settings chung nếu cần), `*.iml`.
    - Node/Expo: `node_modules/`, `.expo/`, `dist/`, `web-build/`, `*.apk`, `*.aab`.
    - OS: `.DS_Store`, `Thumbs.db`. Môi trường: `.env`.
  - `.gitattributes` (`* text=auto eol=lf`; `*.cmd`, `*.bat` dùng `eol=crlf`) và `.editorconfig` (UTF-8, indent 2 cho js/json/html/css, 4 cho java).
  - `mobile/README.md` giữ chỗ:
    - Chủ sở hữu Thịnh, task APP-01..06, cấu trúc thư mục dự kiến ở mục 3.1.
    - Nhắc đọc `docs/CONVENTIONS.md`, lấy mock ở `docs/mock/`.
    - Lệnh gợi ý khởi tạo: `npx create-expo-app@latest mobile --template blank` (chạy ở gốc repo, giữ lại README).
  - `web/README.md` giữ chỗ:
    - Chủ sở hữu Tú, task WEB-01..06, cấu trúc `index.html, css/, js/{config,api,socket,utils,mock}.js, assets/`.
    - Chạy bằng Live Server.
    - CDN STOMP: `https://cdn.jsdelivr.net/npm/@stomp/stompjs@7/bundles/stomp.umd.min.js`.
  - `backend/README.md` giữ chỗ (nội dung thật viết ở 0.4).
  - `docs/` có sẵn thư mục `mock/`, `postman/`, `architecture/`, `report/`, mỗi thư mục có `.gitkeep` nếu đang rỗng.
  - `.github/pull_request_template.md` gồm các mục:
    - Mã task, mô tả, cách test, ảnh chụp (nếu có giao diện).
    - Checklist: "chỉ sửa thư mục của mình", "đúng hợp đồng API", "đã chạy thử".
- **Git:**
  - Commit `chore(COM-01): khởi tạo cấu trúc repo` lên `main`, push.
  - Tạo nhánh `develop` từ `main`, push.
- **Xong khi:** trên GitHub có `main` và `develop` với đúng cấu trúc.

#### Task 0.2 – BE-02: API Contract + mock JSON
- **Mục tiêu:** App và Web code được ngay với `USE_MOCK = true`, không phải chờ backend.
- **Làm:**
  - `docs/API.md` gồm:
    - Phần giới thiệu, base URL, cách đổi IP LAN.
    - Khung response và bảng errorCode.
    - Từng endpoint (8 API): method, URL, request mẫu, response mẫu, các mã lỗi có thể trả.
    - WebSocket: endpoint, topic, type, data, thời điểm phát, cấu hình client (reconnect, RN flags).
    - Mục "Luồng demo" và ghi chú "id minh họa trên Trello khác dữ liệu chuẩn".
  - `docs/CONVENTIONS.md`: toàn bộ mục 4 (config, khung response, format, mock, git) và quy trình làm việc hằng ngày (push trước 22:00, họp 15 phút, PR vào develop).
  - `docs/CHANGELOG-API.md`: mở đầu với dòng `v1.0 – 30/11/2026 – Chốt hợp đồng ban đầu`.
  - `docs/mock/`: 8 file JSON theo mục 4.4 và 5.3, JSON hợp lệ, tiếng Việt UTF-8.
    - `tables.json` đủ 10 bàn. `menu-items.json` đủ 15 món.
    - Các tổng tiền phải cộng đúng.
  - Kiểm tra: chạy một script nhỏ (Node hoặc Python, **không commit script**) để:
    - Parse tất cả file mock.
    - Kiểm tra `total` = tổng `lineTotal`, `itemCount` = tổng `quantity`.
    - Kiểm tra `currentOrder` trong `tables.json` khớp với `orders-open.json`.
- **Git:** commit `docs(BE-02): API contract + mock JSON` lên `develop`, push.
- **Xong khi:** 3 file docs và 8 file mock có trên `develop` và số liệu khớp nhau.

#### Task 0.3 – Kickoff cho nhóm
- **Mục tiêu:** Nam chỉ cần copy một tin nhắn gửi vào nhóm là 2 bạn biết phải làm gì.
- **Làm:** tạo `docs/KICKOFF.md` gồm 3 phần:
  1. **Tin nhắn gửi nhóm** (ngắn, dễ đọc trên điện thoại, kiểu Zalo/Messenger):
     - Link repo, Trello, `docs/API.md`, `docs/CONVENTIONS.md`.
     - Hôm nay Thịnh làm APP-01, Tú làm WEB-01, bắt đầu với `USE_MOCK = true`.
     - Cách clone và tạo nhánh: `git checkout develop && git pull && git checkout -b feature/APP-01-init`.
     - Hạn 23:59 tối nay, PR vào `develop`.
     - Lõi demo phải xong tối T4 02/12.
     - Giờ họp 15 phút mỗi tối (để trống giờ cho Nam điền).
  2. **Checklist cho Nam tự làm tay:**
     - Mời Thịnh và Tú vào repo GitHub (Settings → Collaborators) và vào board Trello.
     - (Tùy chọn) bật bảo vệ nhánh `main`/`develop` (Settings → Branches).
     - Đính kèm PDF kế hoạch vào card "📄 Kế hoạch dự án".
     - Đặt giờ họp tối.
  3. **Nội dung họp kickoff 15 phút:**
     - Đi qua khung response, 8 API, 4 sự kiện WS, tên config, `WAITERS`.
     - Ai làm gì trong hôm nay.
     - Quy trình PR.
     - Câu hỏi Thịnh và Tú cần xác nhận (sau đó tick checklist ở card COM-00 trên Trello).
- **Git:** commit `docs(COM-00): kickoff` lên `develop`, push.
- **Xong khi:** có file và tin nhắn sẵn để copy. **In nguyên văn tin nhắn trong báo cáo cuối.**

#### Task 0.4 – BE-01: Khởi tạo Spring Boot + MySQL + dữ liệu mẫu
- **Mục tiêu:** backend build và chạy được ở cổng 8080, kết nối MySQL, có đủ 4 bảng và dữ liệu mẫu.
- **Làm:**
  - Kiểm tra môi trường: `java -version` (cần 17+), `docker --version`. Thiếu thì hướng dẫn Nam cài.
  - Tạo project theo cây ở mục 7 (có Maven wrapper). Nếu không tải được từ start.spring.io thì tự viết `pom.xml`.
  - `docker-compose.yml` ở gốc repo, **hiện chỉ có service `mysql`:**
    - Image `mysql:8.0`, port 3306, `MYSQL_DATABASE=restaurant_db`, user/password lấy từ biến có giá trị mặc định cho môi trường dev.
    - `--character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci`, `TZ=Asia/Ho_Chi_Minh`.
    - Volume `mysql_data`, có healthcheck.
  - `application.yml`:
    - Datasource đọc `DB_URL`, `DB_USER`, `DB_PASSWORD`, có giá trị mặc định trỏ tới `localhost:3306/restaurant_db`.
    - `ddl-auto: validate`, `sql.init.mode: always`, Jackson, `server.address`, `server.port`, `open-in-view: false`.
    - Thêm `application-local.yml.example`.
  - `schema.sql` và `data.sql` theo mục 5.
  - Các phần code:
    - Entity + enum + repository cho 4 bảng.
    - `ApiResponse<T>` (static `ok(data)`, `ok(message, data)`, `error(code, message)`).
    - `ErrorCode` (enum mang HttpStatus), `BusinessException`, `GlobalExceptionHandler` xử lý: BusinessException, MethodArgumentNotValidException, HttpMessageNotReadableException, MethodArgumentTypeMismatchException, NoResourceFoundException, Exception.
    - `CorsConfig`, `OpenApiConfig` (tiêu đề "CS_420 Restaurant API").
    - `HealthController` (`GET /api/v1/health`). Kéo endpoint này từ BE-03 lên để có cái kiểm tra ngay.
  - `backend/README.md` hướng dẫn:
    - Chạy MySQL: `docker compose up -d mysql`.
    - Chạy backend: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
    - Tìm IP LAN (Windows `ipconfig`, macOS `ipconfig getifaddr en0`, Linux `hostname -I`).
    - Mở firewall cổng 8080.
    - Đường dẫn Swagger.
  - Viết test tối thiểu: context load (có thể bỏ qua nếu không có DB, ghi chú lý do) hoặc unit test cho `GlobalExceptionHandler`/`ApiResponse`.
- **Kiểm tra:**
  - `./mvnw -q verify` qua.
  - Khởi động được, `curl http://localhost:8080/api/v1/health` trả đúng khung.
  - Trong MySQL có 10 bàn, 15 món.
  - Khởi động lại lần 2 không lỗi trùng dữ liệu.
  - Mở được `/swagger-ui.html`.
- **Git:** nhánh `feature/BE-01-init-backend`, commit `feat(BE-01): khởi tạo Spring Boot + MySQL + dữ liệu mẫu`, push. **Chưa merge**, chờ Nam duyệt.
- **Cuối GIAI ĐOẠN 0:**
  - Tạo `docs/PROGRESS-NAM.md` gồm bảng: Mã task | Tên | Hạn | Trạng thái (Chưa làm / Đang làm / Chờ duyệt / Đã duyệt) | Nhánh/PR | Ghi chú.
  - In báo cáo gộp cho 4 task, **kèm nguyên văn tin nhắn kickoff**.
  - Dừng chờ duyệt. Khi Nam "duyệt" thì merge `feature/BE-01-init-backend` vào `develop` rồi mới làm Task 1.

### ▶ Task 1 – BE-03: API đọc dữ liệu bàn và menu + Swagger (hạn T3 01/12)
- **Làm:**
  - `GET /tables`:
    - Kèm `currentOrder` là order `OPEN` của bàn đó (id, orderCode, itemCount = tổng quantity, total, createdAt).
    - Sắp theo `code`.
    - Lấy các order OPEN bằng **1 query**, không N+1.
  - `GET /menu-items`: sắp theo thứ tự category (Món chính → Món phụ → Đồ uống) rồi theo id.
  - Bổ sung mô tả Swagger (`@Operation`, `@Tag`) cho các controller.
  - Tạo Postman collection `docs/postman/CS420.postman_collection.json`:
    - Biến `baseUrl`.
    - Request cho health, tables, menu-items.
- **Kiểm tra:**
  - `curl` cả 3 API; so sánh cấu trúc với `docs/mock/tables.json` và `menu-items.json`. Field phải giống hệt, kể cả field null.
  - Hướng dẫn Nam gọi thử từ điện thoại qua `http://<IP-LAN>:8080/api/v1/tables`.
- **Báo Thịnh và Tú:** soạn sẵn tin nhắn "API bàn và menu đã chạy, đổi `USE_MOCK=false` để thử" kèm cách lấy IP.

### ▶ Task 2 – BE-04 ⭐: API Order (hạn T4 02/12)
- **Làm:**
  - DTO request có validation, DTO response, `OrderMapper`.
  - `OrderService`:
    - `createOrder`: khóa dòng bàn bằng `@Lock(PESSIMISTIC_WRITE)` trong `DiningTableRepository.findByIdForUpdate`.
    - `addItems`, `getOrder`, `listOrders(status)`.
    - Tất cả theo quy tắc ở mục 6.4, có `@Transactional`.
  - `OrderController`: 4 endpoint (POST /orders trả 201).
  - Sau khi đổi dữ liệu thì publish các Spring `ApplicationEvent` (`OrderChangedEvent(type, orderId)`, `TableStatusChangedEvent`). Phần đẩy WebSocket để BE-05 làm. Lúc này listener chỉ log ra console.
  - Unit test `OrderServiceTest` (Mockito) cho các ca:
    - Mở order thành công.
    - Bàn đã có khách → TABLE_OCCUPIED.
    - Món hết → MENU_ITEM_UNAVAILABLE.
    - Thêm món vào order PAID → ORDER_NOT_OPEN.
    - Tổng tiền đúng.
- **Kiểm tra bằng curl:**
  - Mở order cho Bàn 05 → 201. Mở lại → 409.
  - Thêm món → total tăng.
  - Gọi món id 9 → 400.
  - `GET /orders?status=OPEN`.
  - `GET /tables` thấy Bàn 05 `OCCUPIED` và có `currentOrder`.
  - So khớp field với `docs/mock/order.json`.
  - Bổ sung các request này vào Postman collection.

### ▶ Task 3 – BE-05 ⭐: WebSocket STOMP phát sự kiện realtime (hạn T4 02/12)
- **Làm:**
  - `WebSocketConfig`: endpoint `/ws` (không SockJS, allowed origin `*`), simple broker `/topic`.
  - `RealtimeMessage<T>(type, timestamp, data)`.
  - `RealtimeEventListener`:
    - Dùng `@TransactionalEventListener(phase = AFTER_COMMIT)`.
    - Nạp lại Order đầy đủ (transaction mới, read-only) rồi `convertAndSend` lên `/topic/orders`.
    - Với sự kiện bàn thì gửi lên `/topic/tables`.
    - Log mỗi lần phát.
  - `docs/ws-test.html`:
    - Trang HTML thuần, dùng @stomp/stompjs qua CDN.
    - Ô nhập URL server, nút Kết nối.
    - Subscribe 2 topic, in từng message có giờ, tự kết nối lại sau 3 giây.
    - Mục đích: Nam, Thịnh, Tú tự test, và có thể dùng khi demo dự phòng.
- **Kiểm tra:**
  - Mở `ws-test.html`, gọi `POST /orders` bằng curl → thấy `ORDER_CREATED` + `TABLE_STATUS_CHANGED` hiện ngay.
  - Thêm món → thấy `ORDER_ITEMS_ADDED`.
  - So khớp với `docs/mock/ws-order-created.json`.
  - Tắt rồi bật server → ws-test tự kết nối lại.
- **Báo Thịnh và Tú:** soạn tin nhắn "WebSocket đã chạy" kèm hướng dẫn mở `docs/ws-test.html`.
- Sau khi Nam duyệt BE-04 và BE-05, nhắc Nam **ghép thử lõi demo** cùng Thịnh và Tú ngay tối T4.

### ▶ Task 4 – BE-06: Thanh toán + ORDER_PAID (hạn T5 03/12)
- **Làm:**
  - `PayOrderRequest` (paymentMethod có validation).
  - `OrderService.payOrder`:
    - Khóa dòng order.
    - Kiểm tra PAID → 409.
    - Ghi status, paidAt, paymentMethod; bàn chuyển `AVAILABLE`.
    - Publish `ORDER_PAID` + `TABLE_STATUS_CHANGED(AVAILABLE)`.
  - Unit test cho thanh toán và thanh toán lại.
  - Postman: thêm request pay. Tạo folder "Luồng demo" chạy tuần tự: health → tables → create → add items → get → pay → tables.
- **Kiểm tra:**
  - Chạy cả luồng bằng Postman/curl khi `ws-test.html` đang mở.
  - Thấy đủ 5 loại message theo đúng thứ tự.
  - Thanh toán lần 2 → 409.
  - `GET /tables` thấy bàn đã về `AVAILABLE`, `currentOrder: null`.

### ▶ Task 5 – BE-07: Docker Compose + test 3 thiết bị qua LAN (hạn T6 04/12, code freeze 23:59)
- **Làm:**
  - `backend/Dockerfile`: multi-stage, `maven:3.9-eclipse-temurin-17` để build, `eclipse-temurin:17-jre` để chạy, `TZ=Asia/Ho_Chi_Minh`.
  - `docker-compose.yml` thêm service `backend`:
    - Build `./backend`, port 8080.
    - `depends_on: mysql (condition: service_healthy)`.
    - Biến môi trường `DB_URL`, `DB_USER`, `DB_PASSWORD`.
    - `restart: unless-stopped`.
  - `docs/LAN-TEST.md`: checklist test trên 3 thiết bị.
    - Cùng Wi-Fi, IP máy server, mở firewall, `USE_MOCK=false` ở cả 2 client.
    - Chạy kịch bản demo B1–B5 (mục 10).
    - Có bảng ghi lỗi.
  - Hoàn thiện Postman collection. Cập nhật README gốc phần "Chạy toàn bộ bằng 1 lệnh".
- **Kiểm tra:**
  - `docker compose up -d --build` chạy được trên máy sạch (xóa volume thử một lần), `/health` OK.
  - `docker compose stop backend` rồi `start backend` → dữ liệu còn nguyên, `ws-test.html` tự kết nối lại.
- **Sau khi Nam duyệt và cả nhóm test LAN xong:** merge `develop` vào `main`, gắn tag `v1.0`, push tag.

### ▶ Task 6 – COM-03 (phần của Nam): Sơ đồ kiến trúc + báo cáo Back-end (hạn T7 05/12)
- **Làm:**
  - `docs/architecture/architecture.md`, viết bằng Mermaid:
    - Sơ đồ triển khai: 3 thiết bị, server, MySQL, REST, WS.
    - Sơ đồ tuần tự luồng order: App → REST → Service → DB → commit → WS → Web.
    - Sơ đồ tuần tự thanh toán.
    - Sơ đồ ERD 4 bảng.
    - Nếu có `npx @mermaid-js/mermaid-cli` thì xuất thêm PNG.
  - `docs/report/backend.md`: phần Back-end của báo cáo.
    - Vì sao đây là hệ phân tán.
    - Kiến trúc phân lớp.
    - Thiết kế RESTful (tài nguyên, method, mã HTTP, khung JSON).
    - CSDL.
    - Đồng bộ realtime (vì sao WebSocket, phát sau commit, kết nối lại và đồng bộ lại bằng REST).
    - Xử lý tranh chấp (khóa dòng bàn → 409).
    - Chịu lỗi (Docker, dữ liệu bền).
    - Hạn chế và hướng phát triển (xác thực, nhiều server cần message broker như RabbitMQ/Redis, …).
  - `docs/report/README.md`: dàn ý báo cáo tổng, kèm chỗ trống cho phần App (Thịnh) và Web (Tú).

### ▶ Task 7 – COM-04/05 (phần của Nam): Slide + kịch bản demo (hạn T7 05/12 – CN 06/12)
- **Làm:**
  - `docs/DEMO.md`:
    - Chuẩn bị trước giờ demo (router/hotspot riêng, IP, cài APK, mở Web, mở Swagger, mở `ws-test.html` dự phòng).
    - Kịch bản B0–B5 ở mục 10, mỗi bước ghi: người thao tác, câu nói khi trình bày, điều cần chỉ cho hội đồng.
    - Phương án dự phòng khi mất mạng hoặc lỗi.
    - Phần hỏi đáp (mục 10.1).
  - `docs/report/slides-backend.md`: dàn ý và nội dung slide 3–5 của Nam (kiến trúc, công nghệ, RESTful API + JSON), mỗi slide tối đa 5 ý.

---

## 10. KỊCH BẢN DEMO (để thiết kế và test hướng tới)
| # | Thao tác | Điều chứng minh được |
|---|---|---|
| 0 | Máy server chạy `docker compose up -d`; điện thoại cài APK; máy Thu ngân mở Web; tất cả cùng Wi-Fi | Hệ thống chạy trên 3 thiết bị khác nhau |
| 1 | Mở Swagger, gọi `GET /tables` trực tiếp | API RESTful chuẩn JSON, độc lập với giao diện |
| 2 | App: Bàn 05 gọi 2 món, bấm Gửi | Web hiện ngay dưới 1 giây, nhật ký có dòng `[WS] ORDER_CREATED`. Đây là **yêu cầu chính của đề bài** |
| 3 | App: thêm 1 món cho Bàn 05 | Web cập nhật tổng tiền realtime |
| 4 | Web: thanh toán Bàn 05 | App thấy Bàn 05 trống lại, tức đồng bộ 2 chiều |
| 5 | `docker compose stop backend`, chờ, rồi `start backend` | App và Web báo mất kết nối, sau đó tự kết nối lại, dữ liệu còn nguyên (chịu lỗi) |

### 10.1 Câu hỏi hội đồng hay hỏi
- **Vì sao đây là hệ phân tán?** Ba thành phần chạy trên các máy khác nhau và chỉ giao tiếp qua mạng bằng giao thức chuẩn (HTTP/JSON, WebSocket). Server + DB giữ trạng thái chung, client chỉ là nơi hiển thị.
- **Vì sao dùng WebSocket mà không chỉ REST?** Với REST, client phải hỏi thì server mới trả. Muốn Web biết order mới ngay thì server phải chủ động đẩy. WebSocket giữ kết nối 2 chiều nên đẩy được tức thì và nhẹ hơn polling.
- **Hai client có thể thấy dữ liệu khác nhau không?** Có, trong lúc mất kết nối. Khi kết nối lại, client gọi REST để lấy trạng thái mới nhất. Server luôn là nguồn dữ liệu đúng.
- **Hai nhân viên cùng mở một bàn thì sao?** Server khóa dòng bàn trong transaction. Người đến sau nhận 409 `TABLE_OCCUPIED`.
- **Server sập thì sao?** Client hiện mất kết nối và thử lại mỗi 3 giây. Dữ liệu đã lưu trong MySQL nên không mất.
- **API có tuân thủ RESTful không?** URL đặt theo tài nguyên, dùng đúng GET/POST, mã HTTP chuẩn, trả JSON, server không lưu phiên (stateless).

---

## 11. LỊCH TỔNG (để bạn nhắc Nam đúng tiến độ)
| Ngày | Mốc của cả nhóm | Task của Nam |
|---|---|---|
| T2 30/11 | Chốt API và JSON mẫu, dựng repo, khung 3 project | GIAI ĐOẠN 0 (COM-01, BE-02, kickoff, BE-01) |
| T3 01/12 | App và Web hiển thị bàn + menu từ API thật | Task 1 – BE-03 |
| T4 02/12 | **LÕI DEMO:** App gửi order → Web hiện ngay | Task 2 – BE-04, Task 3 – BE-05 |
| T5 03/12 | Thêm món, thanh toán 2 chiều, nhật ký, tự kết nối lại | Task 4 – BE-06 |
| T6 04/12 | Docker, test 3 thiết bị, **23:59 code freeze** | Task 5 – BE-07 |
| T7 05/12 | Báo cáo, sơ đồ, slide, chạy thử demo | Task 6, Task 7 |
| CN 06/12 | **DEMO** | — |

Nếu một task trễ hạn, ưu tiên **lõi demo** (BE-04, BE-05) trước mọi thứ khác và báo Nam ngay trong báo cáo.

---

**BẮT ĐẦU:** đọc kỹ toàn bộ file, kiểm tra trạng thái repo và môi trường, rồi làm **GIAI ĐOẠN 0** (Task 0.1 → 0.4). Xong thì in báo cáo gộp (có nguyên văn tin nhắn kickoff) và dừng chờ Nam duyệt.
