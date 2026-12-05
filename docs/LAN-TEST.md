# LAN-TEST – Checklist test trên 3 thiết bị (BE-07)

Mục tiêu: chứng minh hệ thống chạy trên **3 thiết bị khác nhau**, phối hợp qua mạng:
- **Thiết bị 1:** điện thoại cài App, của Thịnh.
- **Thiết bị 2:** máy Thu ngân chạy Web, của Tú.
- **Thiết bị 3:** máy Server của Nam, chạy Docker gồm MySQL và Backend.

Tất cả dùng **cùng một mạng Wi-Fi**. Nên dùng router hoặc hotspot riêng, không dùng Wi-Fi trường, vì Wi-Fi trường hay chặn các máy nói chuyện với nhau.

---

## A. Chuẩn bị máy Server (Nam)

- [ ] Docker Desktop đang chạy.
- [ ] Ở gốc repo, kéo code mới nhất: `git checkout develop && git pull`.
- [ ] Chạy toàn bộ:
  ```bash
  docker compose up -d --build
  docker compose ps          # mysql: healthy, backend: Up
  ```
- [ ] Kiểm tra trên chính máy server: `curl http://localhost:8080/api/v1/health` ra `"status":"UP"`.
- [ ] Lấy IP LAN: `ipconfig` → dòng `IPv4 Address` của card Wi-Fi. Ghi lại: `IP = ______________`.
- [ ] Xem loại mạng: `Get-NetConnectionProfile` → `NetworkCategory`.
  - Nếu là **Public**, đổi sang Private: Settings → Network → Wi-Fi → Network profile type.
  - Không đổi được thì làm theo hướng dẫn mở firewall cho cả Public ở bước dưới.
- [ ] Mở firewall cổng 8080. Chạy PowerShell bằng **Run as Administrator**:
  ```powershell
  New-NetFirewallRule -DisplayName "CS420 Backend 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow -Profile Private,Domain,Public
  ```
- [ ] Mở `docs/ws-test.html?server=ws://<IP>:8080/ws`, bấm Kết nối, đèn phải xanh. Để trang này mở suốt buổi test.
- [ ] Mở một cửa sổ xem log: `docker compose logs -f backend`.

## B. Chuẩn bị điện thoại (Thịnh)

- [ ] Điện thoại vào **cùng Wi-Fi** với máy server.
- [ ] Mở trình duyệt điện thoại, vào `http://<IP>:8080/api/v1/health`, phải thấy JSON `"UP"`.
- [ ] `mobile/src/config.js`:
  - `API_BASE_URL = "http://<IP>:8080/api/v1"`
  - `WS_URL = "ws://<IP>:8080/ws"`
  - `USE_MOCK = false`
- [ ] Android: đã bật cho phép HTTP thường (cleartext). Expo: `"android": { "usesCleartextTraffic": true }` hoặc plugin `expo-build-properties`.
- [ ] Mở App: sơ đồ bàn hiện 10 bàn từ server, không phải mock.

## C. Chuẩn bị máy Thu ngân (Tú)

- [ ] Máy vào **cùng Wi-Fi**.
- [ ] Trình duyệt mở `http://<IP>:8080/api/v1/tables` ra JSON.
- [ ] `web/js/config.js`:
  - `API_BASE_URL = "http://<IP>:8080/api/v1"`
  - `WS_URL = "ws://<IP>:8080/ws"`
  - `USE_MOCK = false`
- [ ] Mở `http://<IP máy server>:8080/` bằng Chrome: sơ đồ bàn hiện, chấm trạng thái kết nối màu xanh.

---

## D. Kịch bản test B1–B5

Trước khi bắt đầu, mọi bàn phải đang **trống**. Nếu cần làm sạch DB: `docker compose down -v && docker compose up -d --build` (thao tác này **xóa hết order**).

| Bước | Ai | Thao tác | Kết quả mong đợi | Đạt? |
|---|---|---|---|---|
| B1 | Nam | Mở Swagger `http://<IP>:8080/swagger-ui.html`, gọi `GET /tables` | JSON 10 bàn, đúng khung `{success, message, errorCode, data}` | ☐ |
| B2 | Thịnh | App: chọn Bàn 05, gọi 2 món, bấm Gửi | Web hiện order mới **dưới 1 giây**, Bàn 05 đổi đỏ, nhật ký có `ORDER_CREATED`. ws-test và log server có dòng `[WS] ... ORDER_CREATED` | ☐ |
| B3 | Thịnh | App: thêm 1 món cho Bàn 05 | Web cập nhật tổng tiền ngay (`ORDER_ITEMS_ADDED`) | ☐ |
| B4 | Tú | Web: thanh toán Bàn 05 (CASH) | App thấy Bàn 05 trống lại (xanh) ngay; App đang mở màn Bàn 05 thì tự đóng | ☐ |
| B5 | Nam | `docker compose stop backend`, chờ khoảng 10 giây, rồi `docker compose start backend` | App và Web báo **mất kết nối**. Sau khi start thì cả hai **tự kết nối lại** và dữ liệu vẫn còn (Bàn 05 vẫn đúng trạng thái) | ☐ |

**Ca lỗi nên thử thêm:**
- [ ] Hai người cùng mở một bàn trống, gần như cùng lúc (App và Postman): một người thành công, người kia nhận thông báo "Bàn xx đang có khách" (409).
- [ ] Gọi Bánh xèo: App báo "Món Bánh xèo đã hết" (400).
- [ ] Web bấm thanh toán 2 lần: lần 2 báo "đã được thanh toán" (409).
- [ ] Tắt Wi-Fi điện thoại khoảng 10 giây rồi bật lại: App tự kết nối lại và gọi lại `GET /tables`.

---

## E. Bảng ghi lỗi

Gặp lỗi thì ghi vào đây **và** tạo card BUG trên Trello (copy card mẫu "🐞 Cách báo bug").

| # | Bước | Thiết bị | Mô tả lỗi (thấy gì / mong đợi gì) | Ai sửa | Trạng thái |
|---|---|---|---|---|---|
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |
| 5 | | | | | |

---

## F. Khi không kết nối được

| Triệu chứng | Kiểm tra |
|---|---|
| Điện thoại mở `http://<IP>:8080/...` không ra gì | Có cùng Wi-Fi không? Đã mở firewall chưa (mạng Public phải thêm `Public`)? IP đúng chưa (IP đổi khi đổi mạng)? |
| Máy server gọi `localhost` được, máy khác thì không | Firewall, hoặc Wi-Fi bật "AP isolation" (Wi-Fi trường/quán). Chuyển sang hotspot điện thoại |
| App gọi REST được nhưng không nhận realtime | `WS_URL` phải là `ws://` (không phải `http://`), đúng đường dẫn `/ws`; RN có `forceBinaryWSFrames`, `appendMissingNULLonIncoming` chưa? Thử bằng `docs/ws-test.html` trên máy đó |
| Web báo lỗi CORS | Gọi đúng `API_BASE_URL` có `/api/v1` chưa? Server cho phép mọi origin với `/api/**` |
| `docker compose up` báo cổng 8080 đã dùng | Đang chạy backend bằng `mvnw` ở cửa sổ khác: tắt nó đi |
| Mã order bắt đầu không phải `OD-0001` | Bình thường. MySQL không lùi AUTO_INCREMENT khi có giao dịch rollback hoặc chạy test. Muốn đẹp lúc demo: `docker compose down -v` rồi chạy lại |
