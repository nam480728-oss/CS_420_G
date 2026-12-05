# backend/ – Spring Boot REST + WebSocket

**Chủ sở hữu:** Nam. Hợp đồng API: [`docs/API.md`](../docs/API.md).

| | |
|---|---|
| Ngôn ngữ / framework | Java 17, Spring Boot 3.5.16 (Maven wrapper) |
| CSDL | MySQL 8.0 (`restaurant_db`, utf8mb4) qua Spring Data JPA |
| Realtime | WebSocket STOMP `/ws` (BE-05) |
| Tài liệu API | springdoc-openapi 2.10.1 → Swagger UI |

## Chạy bằng Docker (khuyên dùng khi demo)
Ở **gốc repo**: `docker compose up -d --build`. Lệnh này build image từ `backend/Dockerfile` (multi-stage: `maven:3.9-eclipse-temurin-17` để build, `eclipse-temurin:17-jre` để chạy), rồi chạy cùng MySQL. Backend chỉ khởi động khi MySQL đã `healthy`. Các lệnh khác xem [README gốc](../README.md#chạy-toàn-bộ-server-bằng-1-lệnh-docker).

- Trong Docker, backend kết nối `mysql:3306` qua mạng nội bộ của compose, dùng biến môi trường `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- `application-local.yml` **không** được đưa vào image (đã có trong `.dockerignore`).
- Heap Java giới hạn 384 MB (`JAVA_OPTS` trong Dockerfile).
- Sửa code xong thì chạy `docker compose up -d --build backend` để build lại.
- Chạy backend bằng Docker thì **không** chạy `mvnw spring-boot:run` cùng lúc, vì cả hai dùng cổng 8080.

## Yêu cầu (khi phát triển)
- **JDK 17+** (`java -version`). Không cần cài Maven, `mvnw` tự tải về.
- **Docker Desktop** để chạy MySQL (hoặc MySQL 8 cài sẵn trên máy).

## Chạy lần đầu

```bash
# 1. Ở GỐC repo: bật MySQL (lần đầu sẽ tải image mysql:8.0)
docker compose up -d mysql
docker compose ps            # chờ STATUS = healthy

# 2. Tạo file cấu hình local (đã .gitignore, không commit)
cp backend/src/main/resources/application-local.yml.example backend/src/main/resources/application-local.yml
#    Windows PowerShell:
#    Copy-Item backend\src\main\resources\application-local.yml.example backend\src\main\resources\application-local.yml

# 3. Chạy backend
cd backend
./mvnw spring-boot:run       # Windows: mvnw.cmd spring-boot:run
```

Thấy dòng `Started RestaurantApplication` là xong. Kiểm tra:

```bash
curl http://localhost:8080/api/v1/health
# {"success":true,"message":"OK","errorCode":null,"data":{"status":"UP","serverTime":"2026-12-02T11:02:10"}}
```

- Khi khởi động, server tự chạy `schema.sql` (tạo 4 bảng nếu chưa có) và `data.sql` (10 bàn, 30 món bằng `INSERT IGNORE`). Khởi động lại **không** nhân đôi dữ liệu và **không** xóa order.
- Tắt server: `Ctrl + C`. Tắt MySQL: `docker compose stop mysql` (dữ liệu vẫn còn trong volume `mysql_data`).
- Xóa sạch DB để làm lại từ đầu: `docker compose down -v` (**mất hết order**).

## Cấu hình

| Biến môi trường | Mặc định | Ý nghĩa |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3307/restaurant_db?...` | JDBC URL (đã có UTF-8 và múi giờ `Asia/Ho_Chi_Minh`) |
| `MYSQL_PORT` | `3307` | Cổng MySQL Docker trên máy host (dùng trong `docker-compose.yml`) |

> **Vì sao 3307?** MySQL trong Docker được map ra cổng **3307** để không trùng với MySQL/XAMPP cài sẵn trên máy (thường chiếm 3306). Hai bên chạy song song được.
>
> **Xem DB bằng Navicat / MySQL Workbench:** tạo kết nối mới `localhost`, port **3307**, user `root` / `root123` (hoặc `restaurant` / `restaurant123`), database `restaurant_db`. Không cần tự tạo database hay bảng: Docker tạo `restaurant_db`, backend tự chạy `schema.sql` + `data.sql`.
| `DB_USER` | `restaurant` | User MySQL |
| `DB_PASSWORD` | *(trống)* | Mật khẩu. Đặt bằng biến môi trường hoặc trong `application-local.yml` |

Mật khẩu mặc định cho dev trong `docker-compose.yml` là `restaurant123`, khớp với `application-local.yml.example`.

## Cho điện thoại / máy khác trong LAN gọi được

Server nghe ở `0.0.0.0:8080`, nên chỉ cần **cùng Wi-Fi** và **mở firewall**.

**1. Lấy IP LAN của máy server**

| Hệ điều hành | Lệnh |
|---|---|
| Windows | `ipconfig` → dòng `IPv4 Address` của card Wi-Fi |
| macOS | `ipconfig getifaddr en0` |
| Linux | `hostname -I` |

**2. Mở firewall cổng 8080**
- **Windows** (PowerShell chạy *Run as Administrator*):
  ```powershell
  New-NetFirewallRule -DisplayName "CS420 Backend 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow -Profile Private,Domain
  ```
  Lần đầu chạy Java, nếu Windows hỏi *"Allow access"* thì tick **Private networks** rồi bấm Allow. Mạng Wi-Fi phải để chế độ **Private** (Settings → Network → Wi-Fi → Network profile type).
  > ⚠️ Kiểm tra loại mạng: `Get-NetConnectionProfile`. Nếu `NetworkCategory` là **Public** (hay gặp với Wi-Fi trường, quán cà phê, hotspot điện thoại) thì firewall chặn máy khác. Cách 1: đổi Wi-Fi sang **Private** như trên. Cách 2 (không đổi được): thêm `Public` vào rule: `-Profile Private,Domain,Public`, demo xong thì xóa rule bằng `Remove-NetFirewallRule -DisplayName "CS420 Backend 8080"`.
  >
  > IP LAN **đổi khi đổi mạng Wi-Fi**. Mỗi lần đổi mạng phải lấy lại IP và báo Thịnh/Tú sửa `API_BASE_URL`, `WS_URL`.
- **macOS:** System Settings → Network → Firewall → cho phép `java` nhận kết nối đến.
- **Linux (ufw):** `sudo ufw allow 8080/tcp`.

**3. Thử từ điện thoại:** mở trình duyệt, vào `http://<IP-LAN>:8080/api/v1/health`, phải thấy JSON.

## WebSocket (realtime)
- Endpoint: `ws://<IP-LAN>:8080/ws` (STOMP, WebSocket thuần, không SockJS). Topic: `/topic/orders`, `/topic/tables`.
- Sự kiện chỉ phát **sau khi transaction commit** (`@TransactionalEventListener(AFTER_COMMIT)` trong `realtime/RealtimeEventListener`). Mỗi lần phát, console in một dòng, ví dụ:
  ```
  [WS] /topic/orders ORDER_CREATED OD-0001 (Bàn 03)
  [WS] /topic/tables TABLE_STATUS_CHANGED Bàn 03 → OCCUPIED
  ```
- Test nhanh: mở [`docs/ws-test.html`](../docs/ws-test.html), bấm Kết nối, rồi gọi `POST /orders` (Swagger/Postman) → sự kiện hiện ngay.
- Server bật heartbeat STOMP 10 giây để phát hiện kết nối chết.

## Swagger
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Build và test

```bash
./mvnw -q verify             # Windows: mvnw.cmd -q verify
```
- Unit test (`ApiResponseTest`, `GlobalExceptionHandlerTest`, `HealthControllerTest`) không cần DB.
- `RestaurantApplicationTests` cần MySQL đang chạy, mặc định **bỏ qua**. Bật bằng biến `DB_IT=true`:
  ```bash
  DB_IT=true ./mvnw -q verify               # PowerShell: $env:DB_IT='true'; .\mvnw.cmd -q verify
  ```

## Cấu trúc code

```
src/main/java/com/cs420/restaurant/
├── RestaurantApplication.java   # main, đặt múi giờ JVM Asia/Ho_Chi_Minh
├── config/        # CorsConfig, JacksonConfig, OpenApiConfig, WebSocketConfig
├── common/        # ApiResponse, ErrorCode, BusinessException, GlobalExceptionHandler, TimeUtil
├── domain/
│   ├── entity/    # DiningTable, MenuItem, Order, OrderItem
│   └── enums/     # TableStatus, OrderStatus, PaymentMethod
├── repository/    # Spring Data JPA
├── dto/           # request/, response/
├── mapper/        # entity → DTO (BE-03, BE-04)
├── service/       # nghiệp vụ + transaction (BE-03, BE-04)
├── controller/    # REST controller mỏng
└── realtime/      # sự kiện WebSocket (BE-05)
src/main/resources/
├── application.yml
├── application-local.yml.example
├── schema.sql     # 4 bảng
└── data.sql       # dữ liệu mẫu
```

Nguyên tắc: controller mỏng (nhận request → gọi service → bọc `ApiResponse`), nghiệp vụ và transaction ở service, entity không trả thẳng ra ngoài mà luôn map sang DTO, lỗi nghiệp vụ ném `BusinessException(ErrorCode, message)`.

## Lỗi thường gặp

| Triệu chứng | Cách xử lý |
|---|---|
| `Communications link failure` khi khởi động | MySQL chưa chạy hoặc chưa healthy: `docker compose ps` |
| `docker compose up` báo `port is already allocated` | Cổng 3307 đã có chương trình khác dùng. Đổi cổng: `MYSQL_PORT=3308 docker compose up -d mysql` và đặt `DB_URL` trỏ tới cổng đó |
| Navicat không thấy `restaurant_db` | Kết nối đang trỏ 3306 (XAMPP). Đổi sang port **3307** |
| Navicat/XAMPP báo `Plugin caching_sha2_password could not be loaded` | DB tạo trước khi có cờ `mysql_native_password` trong compose. Chạy: `docker exec cs420-mysql mysql -uroot -proot123 -e "ALTER USER 'root'@'%' IDENTIFIED WITH mysql_native_password BY 'root123'; ALTER USER 'restaurant'@'%' IDENTIFIED WITH mysql_native_password BY 'restaurant123';"` |
| `Access denied for user 'restaurant'` | Chưa tạo `application-local.yml` hoặc sai `DB_PASSWORD` |
| `Port 8080 was already in use` | Có server khác đang chạy. Windows: `netstat -ano \| findstr :8080` rồi tắt PID đó |
| Điện thoại không gọi được | Khác Wi-Fi, chưa mở firewall, hoặc dùng `localhost` thay vì IP LAN |
| Log tiếng Việt bị lỗi font trên Windows (`B�n 03`) | `spring-boot:run` đã in UTF-8; chạy `chcp 65001` trong cửa sổ terminal trước khi chạy server để console hiển thị đúng (nên làm trước khi demo) |
| `curl` trên Windows báo 400 "body phải là JSON hợp lệ" với tiếng Việt | curl.exe làm hỏng dấu khi truyền body qua tham số. Dùng Postman/Swagger, hoặc ghi body ra file UTF-8 rồi `curl --data-binary @body.json` |
