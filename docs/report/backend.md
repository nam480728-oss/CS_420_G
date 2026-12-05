# Phần Back-end – RESTful Web Service Java Spring Boot

> Người thực hiện: **Nam**. Mã nguồn: thư mục `backend/`. Hợp đồng API: `docs/API.md`. Sơ đồ: `docs/architecture/`.

## 1. Vì sao đây là một hệ phân tán

Hệ thống gồm **ba thành phần độc lập chạy trên ba thiết bị khác nhau**, chỉ phối hợp với nhau qua mạng (Hình 1):

| Thành phần | Thiết bị | Vai trò |
|---|---|---|
| App React Native | Điện thoại nhân viên | Gọi món, thêm món |
| Web HTML/CSS/JS | Máy Thu ngân | Nhận order, thanh toán |
| Spring Boot + MySQL | Máy Server (Docker) | Xử lý nghiệp vụ, lưu trữ, phát sự kiện |

![Hình 1 – Sơ đồ triển khai](../architecture/img/1-trien-khai.png)
*Hình 1 – Sơ đồ triển khai trên 3 thiết bị.*

Hệ thống thể hiện các đặc trưng của một hệ phân tán:

- **Không chia sẻ bộ nhớ, chỉ trao đổi thông điệp.** Các thành phần chỉ nói chuyện với nhau bằng giao thức chuẩn trên mạng LAN: HTTP/JSON cho lệnh ghi và đọc, WebSocket/STOMP cho thông báo đẩy.
- **Trạng thái dùng chung được quản lý tập trung.** Server và MySQL là *nguồn dữ liệu đúng duy nhất*. Client chỉ giữ bản sao để hiển thị và có thể đồng bộ lại bất cứ lúc nào bằng REST.
- **Đồng thời (concurrency).** Nhiều nhân viên và thu ngân thao tác cùng lúc trên cùng dữ liệu. Server phải bảo đảm tính nhất quán bằng transaction và khóa (mục 6).
- **Chịu lỗi từng phần (partial failure).** Server có thể tắt trong khi client vẫn chạy. Client phát hiện mất kết nối, tự kết nối lại và đồng bộ lại; dữ liệu không mất (mục 7).
- **Trong suốt vị trí.** Client chỉ cần biết `API_BASE_URL` và `WS_URL`. Đổi máy server chỉ cần đổi IP trong cấu hình.

## 2. Công nghệ

| Hạng mục | Lựa chọn | Lý do |
|---|---|---|
| Ngôn ngữ, framework | Java 17, Spring Boot 3.5 | Đề bài yêu cầu Java; Spring Boot có sẵn REST, JPA, WebSocket, validation |
| CSDL | MySQL 8 (InnoDB, utf8mb4) | Có transaction và khóa dòng; lưu tiếng Việt đầy đủ |
| Truy cập dữ liệu | Spring Data JPA (Hibernate 6) | Ánh xạ entity, khóa bi quan `@Lock`, nạp kèm quan hệ `@EntityGraph` |
| Realtime | WebSocket + STOMP, simple broker | Server chủ động đẩy; STOMP có sẵn mô hình topic/subscribe |
| Tài liệu API | springdoc-openapi (Swagger UI) | Hội đồng gọi thử API trực tiếp, độc lập với giao diện |
| Đóng gói | Docker multi-stage + Docker Compose | Chạy cả hệ thống bằng 1 lệnh; tắt/bật để demo chịu lỗi |
| Kiểm thử | JUnit 5, Mockito, MockMvc, JSONAssert, STOMP client | Unit test, contract test, test đầu-cuối |

## 3. Kiến trúc phân lớp

![Hình 2 – Kiến trúc phân lớp](../architecture/img/2-phan-lop.png)
*Hình 2 – Các lớp bên trong Back-end.*

- **Controller** (`controller/`) chỉ nhận request, kiểm tra dữ liệu bằng `@Valid`, gọi service và bọc kết quả vào khung `ApiResponse`. Không chứa nghiệp vụ.
- **Service** (`service/`) chứa toàn bộ nghiệp vụ, mỗi thao tác ghi nằm trong **một transaction** (`@Transactional`). Lỗi nghiệp vụ được ném dưới dạng `BusinessException(ErrorCode, message)`.
- **Repository** (`repository/`) truy vấn DB bằng Spring Data JPA: khóa dòng (`findByIdForUpdate`), nạp kèm bàn và món (`@EntityGraph`), truy vấn tổng hợp (`SUM`) để tránh N+1.
- **DTO + Mapper** (`dto/`, `mapper/`): entity **không bao giờ trả thẳng ra ngoài**, luôn map sang DTO đúng hợp đồng JSON. Nhờ vậy đổi cấu trúc DB không làm vỡ client.
- **Realtime** (`realtime/`): nhận sự kiện nghiệp vụ **sau khi transaction commit** rồi đẩy qua WebSocket.
- **Xử lý lỗi tập trung** (`common/GlobalExceptionHandler`): mọi lỗi, kể cả JSON hỏng, sai kiểu, sai URL, lỗi bất ngờ, đều được đổi thành cùng một khung JSON với mã HTTP phù hợp.

## 4. Thiết kế RESTful API

### 4.1 Tài nguyên và phương thức

| # | Method | URL (`/api/v1`) | Ý nghĩa | HTTP thành công |
|---|---|---|---|---|
| 1 | GET | `/tables` | Danh sách bàn + order đang mở | 200 |
| 2 | GET | `/menu-items` | Danh sách món | 200 |
| 3 | GET | `/health` | Kiểm tra server | 200 |
| 4 | POST | `/orders` | Mở order cho bàn trống | **201** |
| 5 | POST | `/orders/{id}/items` | Thêm món vào order | 200 |
| 6 | GET | `/orders/{id}` | Chi tiết order | 200 |
| 7 | GET | `/orders?status=OPEN` | Lọc order theo trạng thái | 200 |
| 8 | POST | `/orders/{id}/pay` | Thanh toán | 200 |

Nguyên tắc RESTful được áp dụng:
- **URL đặt theo tài nguyên** (danh từ số nhiều: `tables`, `menu-items`, `orders`), quan hệ cha–con thể hiện bằng đường dẫn (`/orders/{id}/items`).
- **Dùng đúng phương thức:** GET chỉ đọc và an toàn (gọi lại không đổi dữ liệu); POST để tạo hoặc thực hiện hành động.
- **Lọc bằng query string:** `?status=OPEN`.
- **Có phiên bản API:** tiền tố `/api/v1`.
- **Không lưu phiên (stateless):** mỗi request tự đủ thông tin, server không giữ session. Nhờ đó client nào cũng gọi được, kể cả sau khi server khởi động lại.

### 4.2 Khung JSON và mã lỗi thống nhất

Mọi response, kể cả khi lỗi, đều cùng một khung:

```json
{ "success": true,  "message": "OK", "errorCode": null, "data": { } }
{ "success": false, "message": "Bàn 05 đang có khách", "errorCode": "TABLE_OCCUPIED", "data": null }
```

| errorCode | HTTP | Khi nào |
|---|---|---|
| `VALIDATION_ERROR` | 400 | Body/param sai, JSON hỏng, quantity ngoài 1–50… |
| `NOT_FOUND` | 404 | Không có bàn/món/order, URL sai |
| `TABLE_OCCUPIED` | 409 | Mở order cho bàn đang có khách |
| `MENU_ITEM_UNAVAILABLE` | 400 | Gọi món đã hết |
| `ORDER_NOT_OPEN` | 409 | Thêm món vào order đã thanh toán |
| `ORDER_ALREADY_PAID` | 409 | Thanh toán lần 2 |
| `INTERNAL_ERROR` | 500 | Lỗi bất ngờ (không lộ chi tiết kỹ thuật ra ngoài) |

Client rẽ nhánh theo `errorCode`, còn `message` (tiếng Việt, chỉ rõ field sai) hiển thị thẳng cho người dùng. Định dạng dữ liệu được thống nhất từ đầu:
- Tiền là số nguyên VND.
- Thời gian dạng `yyyy-MM-ddTHH:mm:ss`, giờ Việt Nam.
- Enum viết IN HOA.
- Các field có thể null (`currentOrder`, `paidAt`…) **luôn có mặt**.

### 4.3 Phát triển song song nhờ hợp đồng API

Ngày đầu, nhóm chốt hợp đồng trong `docs/API.md` cùng 8 file JSON mẫu (`docs/mock/`). App và Web code ngay với `USE_MOCK = true`, không chờ Back-end. Để bảo đảm khi đổi sang `USE_MOCK = false` giao diện không vỡ, Back-end có **contract test**: JSON thật của `GET /tables`, `/menu-items`, `/orders/{id}`, `/orders?status=OPEN`, lỗi 409 và 3 sự kiện WebSocket được so **khớp tuyệt đối** (đủ field, đúng thứ tự, kể cả field null) với các file mock.

## 5. Cơ sở dữ liệu

![Hình 3 – ERD](../architecture/img/7-erd.png)
*Hình 3 – Lược đồ quan hệ 4 bảng.*

- 4 bảng: `dining_tables`, `menu_items`, `orders`, `order_items`. InnoDB, `utf8mb4`, khóa ngoại đầy đủ.
- `order_items` **chụp lại** `item_name` và `unit_price` lúc gọi món, nên đổi giá menu không làm sai hóa đơn cũ.
- `orders.total` được tính lại mỗi khi thêm món. `itemCount` (tổng số lượng) được tính khi trả về.
- Khởi tạo bằng `schema.sql` (`CREATE TABLE IF NOT EXISTS`) và `data.sql` (`INSERT IGNORE` với id cố định), chạy mỗi lần server khởi động. Hibernate chỉ `validate` lược đồ. Nhờ vậy **khởi động lại server không nhân đôi dữ liệu và không xóa order**, đây là điều kiện để demo tắt/bật server.
- **Tránh N+1:** `GET /tables` chỉ chạy **2 câu SQL** cho cả 10 bàn: 1 câu lấy danh sách bàn, 1 câu `SUM` gom mọi order OPEN. Đã kiểm chứng bằng general log của MySQL.

## 6. Đồng bộ realtime

### 6.1 Vì sao dùng WebSocket

Nếu chỉ dùng REST, Web Thu ngân phải liên tục hỏi lại server (polling), vừa chậm vừa tốn tài nguyên. **WebSocket** giữ một kết nối hai chiều lâu dài, cho phép **server chủ động đẩy** thông báo ngay khi có thay đổi. Giao thức **STOMP** chạy trên WebSocket cung cấp mô hình publish/subscribe theo topic.

| Topic | Sự kiện | Dữ liệu |
|---|---|---|
| `/topic/orders` | `ORDER_CREATED`, `ORDER_ITEMS_ADDED`, `ORDER_PAID` | Object Order đầy đủ (giống REST) |
| `/topic/tables` | `TABLE_STATUS_CHANGED` | `{ tableId, status }` |

### 6.2 Phát sự kiện SAU KHI commit

![Hình 4 – Tuần tự gọi món](../architecture/img/3-tuan-tu-goi-mon.png)
*Hình 4 – App gửi order, Web nhận ngay.*

Service không gửi WebSocket trực tiếp. Nó phát một `ApplicationEvent` nội bộ. `RealtimeEventListener` nhận sự kiện với `@TransactionalEventListener(phase = AFTER_COMMIT)`, nạp lại Order trong **một transaction mới chỉ đọc**, rồi mới `convertAndSend`. Cách này đảm bảo:
- **Không báo dữ liệu chưa tồn tại.** Nếu transaction rollback (ví dụ bàn đã có khách → 409), sẽ không có sự kiện nào. Client đã nhận sự kiện thì dữ liệu chắc chắn nằm trong DB.
- **Lỗi đẩy WebSocket không làm hỏng lệnh ghi.** Dữ liệu đã commit, client sẽ tự đồng bộ lại bằng REST.

Đo thực tế: từ lúc gửi `POST /orders` đến lúc client WebSocket nhận sự kiện là **khoảng 142 ms**, đạt yêu cầu "dưới 1 giây".

### 6.3 Đồng bộ hai chiều

![Hình 5 – Tuần tự thanh toán](../architecture/img/4-tuan-tu-thanh-toan.png)
*Hình 5 – Web thanh toán, App thấy bàn trống lại.*

App ghi thì Web nhận, Web ghi thì App nhận, vì **mọi lệnh ghi đều đi qua server**, và server phát sự kiện cho **tất cả** client đang subscribe. Hai client không bao giờ nói chuyện trực tiếp với nhau.

## 7. Xử lý tranh chấp (concurrency)

![Hình 6 – Tranh chấp bàn](../architecture/img/6-tranh-chap-ban.png)
*Hình 6 – Hai nhân viên mở cùng một bàn.*

- **Mở order:** service đọc dòng bàn bằng `SELECT … FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`). Người đến sau phải chờ người đến trước commit, sau đó đọc lại thấy bàn đã `OCCUPIED` và nhận **409 `TABLE_OCCUPIED`**. Kiểm chứng: gửi 2 request song song cho Bàn 07 thì đúng 1 cái nhận 201, 1 cái nhận 409.
- **Thêm món và thanh toán:** khóa dòng order, nên hai lần thêm món đồng thời không ghi đè `total` của nhau, và không thể thêm món vào order vừa được thanh toán (409 `ORDER_NOT_OPEN`). Thanh toán khóa thêm dòng bàn để không chen ngang lượt mở order mới.
- **Thanh toán lần 2** nhận 409 `ORDER_ALREADY_PAID`, thông tin thanh toán lần đầu không bị ghi đè.

## 8. Chịu lỗi và triển khai

![Hình 7 – Kết nối lại](../architecture/img/5-tuan-tu-ket-noi-lai.png)
*Hình 7 – Server tắt/bật, client tự kết nối lại.*

- **Docker Compose** chạy 2 container: `cs420-mysql` (dữ liệu nằm trong volume `mysql_data`) và `cs420-backend`. Backend chỉ khởi động khi MySQL đã *healthy*, và có `restart: unless-stopped`.
- **Dữ liệu bền:** dữ liệu nằm trong MySQL nên server tắt không làm mất order.
- **Client tự phục hồi:** thư viện STOMP được cấu hình `reconnectDelay: 3000`. Mỗi lần kết nối lại, client subscribe lại và gọi REST để lấy trạng thái mới nhất, nên những sự kiện bị lỡ trong lúc mất kết nối được bù lại.
- **Heartbeat STOMP 10 giây** giúp phát hiện kết nối chết khi Wi-Fi rớt.
- **Kiểm chứng:**
  - `docker compose stop backend` lúc 15:18:28, client báo mất kết nối và thử lại mỗi 3 giây.
  - `docker compose start backend` lúc 15:18:41, client tự kết nối lại lúc 15:18:49.
  - Order đang mở và các order đã thanh toán vẫn còn nguyên.
  - Dựng lại từ đầu (`down -v` rồi `up`): backend sẵn sàng sau 19 giây.

## 9. Kiểm thử

| Loại | Công cụ | Nội dung | Kết quả |
|---|---|---|---|
| Unit test | JUnit 5 + Mockito | `OrderService`: mở order, bàn có khách, món hết, thêm món vào order đã đóng, tổng tiền, thanh toán, thanh toán lại, thứ tự kiểm tra, sự kiện phát ra | Qua |
| Contract test | MockMvc + JSONAssert (STRICT) | JSON thật khớp tuyệt đối `docs/mock/*.json` | Qua |
| Validation | MockMvc | 400 với từng field sai, message tiếng Việt chỉ rõ field | Qua |
| Tích hợp DB | Spring Boot Test + MySQL | Dữ liệu mẫu, truy vấn tóm tắt order, sắp xếp menu | Qua |
| Đầu-cuối realtime | Server thật + STOMP client | REST ghi → nhận đúng sự kiện; request lỗi không sinh sự kiện; luồng tới thanh toán | Qua |
| API thủ công | Postman (23 request, 57 kiểm tra) | Đọc dữ liệu, Order, folder "Luồng demo" | 57/57 |
| Hệ thống | Docker + client WebSocket | Tắt/bật server, máy sạch, tranh chấp 2 request song song | Qua |

Tổng cộng **65 test tự động** chạy bằng `mvnw verify`.

## 10. Hạn chế và hướng phát triển

| Hạn chế hiện tại | Hướng phát triển |
|---|---|
| Không có đăng nhập, phân quyền; WebSocket không xác thực | JWT cho REST, xác thực khi CONNECT STOMP, phân quyền nhân viên / thu ngân / quản lý |
| Một server duy nhất (simple broker trong bộ nhớ), là điểm lỗi đơn | Chạy nhiều instance sau load balancer; thay simple broker bằng message broker ngoài (RabbitMQ STOMP relay, Redis Pub/Sub, Kafka) để sự kiện tới được client ở mọi instance |
| MySQL một node | Replication (primary–replica), sao lưu định kỳ |
| Client mất kết nối thì lỡ sự kiện, phải tải lại toàn bộ bằng REST | Gắn số thứ tự/phiên bản cho sự kiện để client chỉ lấy phần thiếu |
| HTTP/WS không mã hóa (dùng trong LAN) | HTTPS/WSS với chứng chỉ |
| Thiếu nghiệp vụ: bếp, giảm giá, in hóa đơn, báo cáo doanh thu, CRUD menu/bàn | Bổ sung theo cùng kiến trúc: thêm topic `/topic/kitchen`, API quản trị |
| Khóa bi quan đơn giản nhưng giữ khóa trong lúc chờ | Khóa lạc quan (`@Version`) khi tải lớn hơn |
