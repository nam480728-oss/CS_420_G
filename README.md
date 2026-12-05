# CS_420_G – Hệ thống gọi món nhà hàng phân tán

Đồ án môn **Hệ Phân Tán (CS_420)**. Hệ thống gồm 3 thành phần chạy trên 3 thiết bị khác nhau, giao tiếp với nhau qua mạng LAN/Wi-Fi:

- **Back-end** Java Spring Boot: RESTful Web Service (JSON) kết nối MySQL, xử lý nghiệp vụ, đẩy sự kiện realtime qua WebSocket STOMP.
- **App điện thoại** React Native (Expo) cho nhân viên phục vụ: xem sơ đồ bàn, menu, gọi món, thêm món.
- **Web Thu ngân** HTML/CSS/JS: nhận order realtime, thanh toán, xem nhật ký sự kiện.

Khi nhân viên order món trên App, dữ liệu được gửi lên Server Java và **hiển thị đồng bộ ngay** trên Web của thu ngân.

## Kiến trúc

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
- **Luồng lõi:** App `POST /orders` → server lưu DB trong 1 transaction → **sau khi commit** phát `ORDER_CREATED` (`/topic/orders`) và `TABLE_STATUS_CHANGED` (`/topic/tables`) → Web hiện ngay (< 1 giây).
- **Chiều ngược lại:** Web `POST /orders/{id}/pay` → server phát `ORDER_PAID` + `TABLE_STATUS_CHANGED` → App thấy bàn trống lại.
- **Chịu lỗi:** server tắt thì client báo "mất kết nối" và thử lại mỗi 3 giây; server bật lại thì client tự kết nối và gọi lại REST để đồng bộ. Dữ liệu nằm trong MySQL nên không mất.

## Phân công và ranh giới thư mục

| Người | Phụ trách | Thư mục | Công nghệ |
|---|---|---|---|
| **Nam** | Back-end, giao việc, merge PR, ghép dự án | `backend/`, `docs/`, file ở gốc repo | Java 17, Spring Boot 3, MySQL 8, WebSocket STOMP, Docker |
| **Thịnh** | App cho nhân viên phục vụ | `mobile/` | React Native (Expo), axios, @stomp/stompjs, AsyncStorage |
| **Tú** | Web cho thu ngân | `web/` | HTML/CSS/JS thuần, @stomp/stompjs |

> **Mỗi người chỉ sửa thư mục của mình.** Mọi thay đổi vào `develop` qua Pull Request, Nam review và merge.
> Cần đổi hợp đồng API (field, URL, mã lỗi) thì báo Nam, **không tự đổi**.

## Cấu trúc repo

```
CS_420_G/
├── README.md                 # file này
├── docker-compose.yml        # MySQL (+ backend ở BE-07)
├── .github/                  # template PR
├── backend/                  # Nam  – Spring Boot
├── mobile/                   # Thịnh – React Native (Expo)
├── web/                      # Tú   – Web Thu ngân
└── docs/
    ├── API.md                # hợp đồng API (đọc trước khi code)
    ├── CONVENTIONS.md        # thống nhất chung
    ├── CHANGELOG-API.md      # lịch sử thay đổi hợp đồng
    ├── KICKOFF.md            # tin nhắn kickoff + checklist
    ├── mock/                 # JSON mẫu để App/Web code khi USE_MOCK = true
    ├── postman/              # Postman collection
    ├── architecture/         # sơ đồ kiến trúc
    └── report/               # báo cáo
```

## Cách chạy

### Chạy toàn bộ server bằng 1 lệnh (Docker)
Chỉ cần **Docker Desktop**, không cần cài Java hay MySQL.

**Windows:** nhấp đúp `run.bat`, hoặc gõ `.\run` trong PowerShell. Lệnh tự mở Docker Desktop nếu chưa bật, đợi server sẵn sàng rồi in link Web Thu ngân, Swagger và địa chỉ cho máy khác. Sau khi sửa code Java thì dùng `.\run build`.

**Hoặc chạy trực tiếp bằng Docker:**

```bash
docker compose up -d --build                   # MySQL 8 + Backend Spring Boot (lần đầu mất vài phút)
docker compose ps                              # mysql: healthy, backend: Up
curl http://localhost:8080/api/v1/health       # {"success":true,...,"data":{"status":"UP",...}}
docker compose logs -f backend                 # xem log, có dòng [WS] mỗi khi phát sự kiện
```

| Lệnh | Dùng khi |
|---|---|
| `docker compose stop backend` / `start backend` | Demo chịu lỗi: tắt/bật server, dữ liệu vẫn còn |
| `docker compose down` | Tắt hết, **giữ** dữ liệu |
| `docker compose down -v` | Tắt hết và **xóa sạch** DB (về 10 bàn trống, 30 món) |
| `docker compose up -d --build backend` | Build lại backend sau khi sửa code |

- **Web Thu ngân: `http://<IP-LAN>:8080/`** (Back-end phục vụ luôn thư mục `web/`, máy thu ngân chỉ cần trình duyệt)
- REST: `http://<IP-LAN>:8080/api/v1` · WebSocket: `ws://<IP-LAN>:8080/ws` · Swagger: `http://<IP-LAN>:8080/swagger-ui.html`
- Test WebSocket: mở [`docs/ws-test.html`](docs/ws-test.html). Postman: import [`docs/postman/CS420.postman_collection.json`](docs/postman/CS420.postman_collection.json).
- Test trên 3 thiết bị qua Wi-Fi: làm theo [`docs/LAN-TEST.md`](docs/LAN-TEST.md) (IP LAN, firewall, kịch bản B1–B5).

### Back-end khi phát triển (Nam)
Cần JDK 17. Chi tiết xem [`backend/README.md`](backend/README.md).

```bash
docker compose up -d mysql                     # chỉ MySQL (cổng 3307 trên máy)
cd backend && ./mvnw spring-boot:run           # Windows: mvnw.cmd spring-boot:run
```

### App điện thoại (Thịnh)
Cần Node.js 20+ và app **Expo Go** trên điện thoại (cùng Wi-Fi với máy chạy server). Chi tiết xem [`mobile/README.md`](mobile/README.md).

```bash
cd mobile
npm install
npx expo start          # điện thoại quét QR bằng Expo Go
```
Lần đầu App chạy bằng dữ liệu mẫu. Ở Sơ đồ bàn bấm **"Đang dùng dữ liệu mẫu ⚙"**, nhập IP máy server (hoặc dán `http://<IP-LAN>:8080/`) → **Kết nối server**. App nhớ địa chỉ cho lần sau.

`mobile/mock-server/` là server giả bằng Node chỉ để Thịnh test khi chưa có Back-end; **khi demo dùng Back-end Java**, không chạy server giả (cũng chiếm cổng 8080).

### Web Thu ngân (Tú)
Xem [`web/README.md`](web/README.md). Server đang chạy thì mở `http://<IP-LAN>:8080/`. Khi code giao diện có thể mở `web/index.html` bằng Live Server (VS Code).

### Cấu hình kết nối của client
App (`mobile/src/config.js`) và Web (`web/js/config.js`) dùng **cùng tên biến**:

```js
API_BASE_URL = "http://<IP-LAN>:8080/api/v1"
WS_URL       = "ws://<IP-LAN>:8080/ws"
USE_MOCK     = true     // false khi Nam báo API xong
WAITERS      = ["Nam", "Thịnh", "Tú", "Nhân viên 4"]   // chỉ App dùng
```

Điện thoại **không dùng `localhost`**, phải dùng IP LAN của máy server.

## Liên kết

- Board Trello: https://trello.com/b/VQPpFWGg
- Repo: https://github.com/nam480728-oss/CS_420_G
- Hợp đồng API: [`docs/API.md`](docs/API.md)
- Quy ước chung: [`docs/CONVENTIONS.md`](docs/CONVENTIONS.md)

## Lịch sprint (30/11 → 06/12/2026)

| Ngày | Mốc |
|---|---|
| T2 30/11 | Chốt API và JSON mẫu, dựng repo, khung 3 project |
| T3 01/12 | App và Web hiển thị bàn + menu từ API thật |
| T4 02/12 | **Lõi demo:** App gửi order → Web hiện ngay |
| T5 03/12 | Thêm món, thanh toán 2 chiều, nhật ký, tự kết nối lại |
| T6 04/12 | Docker, test 3 thiết bị qua LAN, **23:59 code freeze** |
| T7 05/12 | Báo cáo, sơ đồ, slide, chạy thử demo |
| CN 06/12 | **DEMO** |
