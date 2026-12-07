# CS_420_G – Hệ thống quản lý nhà hàng phân tán với Java RESTful Web Service

Đồ án môn **Hệ Phân Tán (CS420G)** · Nhóm 18 · GVHD: Nguyễn Minh Nhật · Đại học Duy Tân

| Thành viên | MSSV | Phụ trách |
|---|---|---|
| Nguyễn Đăng Nam | 29211327201 | Back-end Java, CSDL, Docker, ghép hệ thống |
| Nguyễn Đăng Thịnh | 29210258195 | App điện thoại cho nhân viên phục vụ |
| Nguyễn Lê Anh Tú | 29211352819 | Web cho thu ngân |

## 1. Ý tưởng

Nhân viên phục vụ gọi món trên **App điện thoại**. Đơn được gửi lên **Server Java** và hiện ngay trên **Web của thu ngân** mà không cần tải lại trang. Thu ngân thanh toán trên Web thì App cũng thấy ngay bàn đã trống.

Bài toán gồm các yêu cầu điển hình của hệ phân tán:
- Nhiều thiết bị cùng nhìn thấy **một trạng thái chung**.
- Nhiều người cùng ghi một lúc mà **không sai dữ liệu**.
- Server sập rồi bật lại thì **không mất dữ liệu**.

## 2. Kiến trúc

![Sơ đồ triển khai](docs/architecture/img/1-trien-khai.png)

- **Server Java Spring Boot + MySQL** (chạy bằng Docker) là **nguồn dữ liệu đúng duy nhất**.
- **App** (React Native/Expo) và **Web** (HTML/CSS/JS) chỉ là client. Hai client này:
  - **ghi dữ liệu qua REST** (HTTP/JSON);
  - **nhận thay đổi qua WebSocket STOMP**, với 2 kênh `/topic/orders` và `/topic/tables`.
- Các thành phần chỉ nói chuyện với nhau qua mạng LAN/Wi-Fi.

| Thành phần | Công nghệ |
|---|---|
| Back-end | Java 17, Spring Boot 3.5, Spring Data JPA, WebSocket STOMP, Swagger/OpenAPI |
| CSDL | MySQL 8 (4 bảng: bàn, món, order, chi tiết order) |
| App | React Native (Expo SDK 58), axios, @stomp/stompjs, chạy bằng Expo Go |
| Web | HTML/CSS/JavaScript thuần, @stomp/stompjs |
| Triển khai | Docker Compose (2 container: `cs420-mysql`, `cs420-backend`) |

## 3. Cách làm

1. **Chốt hợp đồng API từ ngày đầu.** Nhóm thống nhất 8 API REST dưới `/api/v1` và các file JSON mẫu trong `docs/mock/`. Nhờ vậy App và Web code song song bằng dữ liệu giả, không phải chờ Back-end.
2. **Khung JSON chung** cho mọi response: `{success, message, errorCode, data}`. Lỗi dùng mã HTTP chuẩn (400/404/409/500) kèm `errorCode`.
3. **Đồng bộ realtime sau khi commit.** Mỗi thao tác ghi (tạo order, thêm món, thanh toán) chạy trong một transaction. Chỉ **sau khi commit** server mới phát sự kiện, dùng `@TransactionalEventListener(AFTER_COMMIT)`. Vì vậy client không bao giờ nhận dữ liệu chưa được lưu.
4. **Chống tranh chấp bằng khóa dòng.** Server dùng `SELECT … FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`) để khóa dòng bàn và order. Khi 2 người cùng mở một bàn, đúng 1 người nhận **201**, người kia nhận **409 `TABLE_OCCUPIED`**.
5. **Chịu lỗi.** Khi server tắt, client báo mất kết nối và cứ 3 giây thử lại một lần. Khi server lên lại, client tự kết nối và gọi REST để đồng bộ. Dữ liệu nằm trong MySQL (Docker volume) nên không mất.
6. **Triển khai một lệnh.** Chạy `run.bat` để bật Docker, đợi server sẵn sàng rồi in địa chỉ LAN cho các máy khác.

![Luồng gọi món](docs/architecture/img/3-tuan-tu-goi-mon.png)

## 4. Kết quả

- Order gửi từ App hiện trên Web **dưới 1 giây**. Thanh toán trên Web làm App cập nhật ngay, tức là **đồng bộ hai chiều**.
- Hai request song song mở cùng một bàn cho kết quả **201 + 409**, không bao giờ có 2 order cho 1 bàn.
- Khi tắt rồi bật lại server, App và Web tự kết nối lại và dữ liệu còn nguyên.
- Có **65 test tự động** (unit, contract test so JSON với `docs/mock/`, tích hợp MySQL, đầu-cuối với STOMP client thật), chạy bằng `mvnw verify`, đều qua.
- Hạn chế: chưa có đăng nhập và phân quyền; mới có một server, một MySQL.
- Hướng phát triển: JWT, message broker ngoài (RabbitMQ/Redis) để chạy nhiều server, replication MySQL.

## 5. Cách chạy

**Server** (chỉ cần Docker Desktop):
```powershell
.\run            # bật MySQL + Server Java, in link và IP LAN
.\run build      # build lại sau khi sửa code Java
docker compose stop        # tắt
docker compose down -v     # xóa sạch dữ liệu
```
- Web Thu ngân: `http://<IP-LAN>:8080/`
- Swagger: `http://<IP-LAN>:8080/swagger-ui.html`
- WebSocket: `ws://<IP-LAN>:8080/ws`

**App** (Node.js 20+, điện thoại cài Expo Go, cùng Wi-Fi với máy server):
```powershell
cd mobile
npm install
npx expo start   # điện thoại quét QR bằng Expo Go
```
Trong App, bấm dòng **⚙** ở Sơ đồ bàn, nhập IP LAN của máy server, rồi bấm **Kết nối server**.

> Chỉ dùng IP của card Wi-Fi, không dùng IP `vEthernet (WSL)`. Mỗi khi đổi mạng: chạy lại `npx expo start` và nhập IP mới trong App.

## 6. Cấu trúc thư mục

```text
backend/   Server Java Spring Boot (REST + WebSocket + JPA) và test
mobile/    App React Native (Expo) cho nhân viên phục vụ
web/       Web thu ngân (Server Java phục vụ luôn thư mục này)
docs/      mock/ (JSON mẫu, test dùng) · postman/ · architecture/img/ (sơ đồ) · ws-test.html
docker-compose.yml, run.bat, start-server.ps1   Triển khai
```

**File code chính về hệ phân tán** (trong `backend/src/main/java/com/cs420/restaurant/`):
- `realtime/RealtimeEventListener.java`: phát sự kiện WebSocket sau khi commit.
- `service/OrderService.java`: transaction cho tạo order, thêm món, thanh toán.
- `repository/DiningTableRepository.java`, `repository/OrderRepository.java`: khóa dòng chống tranh chấp.
- `config/WebSocketConfig.java`: endpoint `/ws` và broker `/topic`.
