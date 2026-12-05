# DEMO.md – Kịch bản demo trước hội đồng (CN 06/12/2026)

**Mục tiêu:** trong khoảng 8–10 phút, chứng minh đúng yêu cầu đề bài:
1. Back-end là **RESTful Web Service Java** trả **JSON**, kết nối CSDL.
2. **Cả App lẫn Web đều gọi API** của Java Web Service.
3. **Nhân viên order trên App, dữ liệu lên Server Java và hiện đồng bộ ngay trên Web Thu ngân.**
4. (Điểm cộng cho môn Hệ Phân Tán) Đồng bộ hai chiều, xử lý tranh chấp, chịu lỗi khi server tắt/bật.

**Vai trò:**

| Người | Thiết bị | Việc |
|---|---|---|
| **Nam** | Máy Server (laptop chiếu lên máy chiếu) | Dẫn chuyện, giới thiệu kiến trúc, Swagger, log `[WS]`, tắt/bật server |
| **Thịnh** | Điện thoại chạy App bằng Expo Go (laptop Thịnh chạy `npx expo start`) | Thao tác App. Nên chiếu màn hình điện thoại (scrcpy hoặc Zoom) |
| **Tú** | Máy Thu ngân | Thao tác Web, chỉ vào khung nhật ký realtime |

---

## 1. Chuẩn bị (tối T7 và sáng CN)

### 1.1 Mạng
- [ ] Mang **router hoặc hotspot riêng**. Đừng dùng Wi-Fi của trường, vì Wi-Fi trường hay chặn các máy nói chuyện với nhau (AP isolation). Hotspot từ một điện thoại **thứ tư** là phương án dễ nhất.
- [ ] Cả 3 thiết bị vào cùng mạng đó. Ghi tên Wi-Fi và mật khẩu ra giấy.

### 1.2 Máy Server (Nam)
- [ ] Sạc đầy, cắm điện. Tắt chế độ ngủ và tắt Windows Update.
- [ ] Docker Desktop đang chạy. Code đã ở bản `main`, tag `v1.0`.
- [ ] Làm sạch dữ liệu để mã order đẹp (`OD-0001`) và mọi bàn đều trống:
  ```powershell
  cd D:\CS_420_G
  docker compose down -v
  docker compose up -d --build
  docker compose ps                 # mysql healthy, backend Up
  ```
- [ ] Lấy IP: `ipconfig` → ghi `IP = ____________`. IP này nhập vào màn **Server ⚙** của App (xem 1.3), không cần sửa code.
- [ ] Mở firewall cổng 8080 (PowerShell **Run as Administrator**):
  ```powershell
  New-NetFirewallRule -DisplayName "CS420 Backend 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow -Profile Private,Domain,Public
  ```
- [ ] Mở sẵn các tab và cửa sổ sau, sắp theo thứ tự sẽ dùng:
  1. Slide.
  2. Swagger: `http://<IP>:8080/swagger-ui.html`
  3. Terminal **log**: `chcp 65001` rồi `docker compose logs -f --tail 20 backend` (phóng chữ to).
  4. `docs/ws-test.html?server=ws://<IP>:8080/ws`, đã bấm **Kết nối** (dự phòng).
  5. Terminal **lệnh** để gõ `docker compose stop/start backend`.
  6. Postman, đã import collection, folder "Luồng demo" (dự phòng).

### 1.3 Điện thoại (Thịnh)
- [ ] Nhóm **không build APK**, App chạy qua LAN bằng **Expo Go**. Điện thoại cài Expo Go bản mới nhất (App dùng Expo SDK 58). Laptop Thịnh: `git checkout develop && git pull`, rồi `cd mobile && npm install && npx expo start`, điện thoại quét QR. Laptop Thịnh, điện thoại và máy Server **cùng một Wi-Fi**.
- [ ] Lần đầu App mở ở **dữ liệu mẫu** (dòng "Đang dùng dữ liệu mẫu ⚙"). Bấm dòng đó, nhập `<IP>` (hoặc dán `http://<IP>:8080/`) → **Kết nối server**. App thử `/health` rồi mới lưu, lần sau tự nhớ. Đúng thì dòng đổi thành **"Server ⚙"**.
- [ ] Mở trình duyệt điện thoại vào `http://<IP>:8080/api/v1/health`, phải thấy `"UP"`.
- [ ] Mở App, chọn nhân viên **Thịnh**, đứng ở màn **Sơ đồ bàn**: 10 bàn đều xanh.
- [ ] Độ sáng tối đa, tắt thông báo (Không làm phiền), sạc đầy.

### 1.4 Máy Thu ngân (Tú)
- [ ] Mở `http://<IP máy server>:8080/` bằng Chrome, góc trên phải hiện "Đã kết nối". Không bấm F5 trong lúc server đang tắt ở bước demo chịu lỗi.
- [ ] Chấm kết nối màu **xanh**, sơ đồ bàn đúng 10 bàn, nhật ký đang trống.
- [ ] Bật loa để có âm báo order mới. Zoom trình duyệt khoảng 125% cho dễ nhìn.

### 1.5 Ba mươi phút trước giờ demo: chạy thử nhanh
- [ ] Chạy toàn bộ B2 → B4 một lượt. Sau đó `docker compose down -v && docker compose up -d --build` để làm sạch lại, rồi kiểm tra App và Web tự kết nối lại.
- [ ] Đặt điện thoại và máy Thu ngân sao cho hội đồng nhìn được cả hai cùng lúc.

---

## 2. Kịch bản B0–B5

> Mỗi bước gồm 3 phần: **Thao tác** (ai làm gì), **Nói** (câu gợi ý), **Chỉ cho hội đồng** (điều cần họ nhìn thấy).

### B0 – Giới thiệu hệ thống (≈1 phút) · Nam
- **Thao tác:** chiếu slide sơ đồ triển khai (`docs/architecture/img/1-trien-khai.png`). Chỉ vào 3 thiết bị thật trên bàn.
- **Nói:** *"Hệ thống gồm 3 thành phần chạy trên 3 thiết bị khác nhau: App trên điện thoại cho nhân viên, Web cho thu ngân, và Server Java Spring Boot cùng MySQL chạy bằng Docker trên laptop này. Ba thiết bị chỉ giao tiếp với nhau qua mạng Wi-Fi bằng HTTP/JSON và WebSocket. Server là nguồn dữ liệu đúng duy nhất."*
- **Chỉ cho hội đồng:** 3 thiết bị riêng biệt; `docker compose ps` có 2 container đang chạy.

### B1 – RESTful API độc lập với giao diện (≈1 phút) · Nam
- **Thao tác:** trong Swagger, mở `GET /api/v1/tables` → *Try it out* → *Execute*. Cuộn qua danh sách 8 API.
- **Nói:** *"Đây là Web Service RESTful. URL đặt theo tài nguyên, dùng đúng GET/POST, mã HTTP chuẩn, và mọi response có cùng khung JSON gồm success, message, errorCode, data. App và Web chỉ là hai client gọi cùng bộ API này."*
- **Chỉ cho hội đồng:** khung `{success, message, errorCode, data}`; 10 bàn `AVAILABLE`, `currentOrder: null`; mã HTTP 200.

### B2 – App order → Web hiện ngay ⭐ YÊU CẦU CHÍNH (≈2 phút) · Thịnh → Tú
- **Thao tác:**
  - **Thịnh:** chọn **Bàn 05** → chọn *Phở bò tái ×2* (ghi chú "ít hành") và *Trà chanh ×1* → bấm **Gửi**.
  - **Tú:** không bấm gì, chỉ vào màn hình.
- **Nói:**
  - Thịnh: *"Em gửi order Bàn 05 từ điện thoại…"*
  - Nam: *"App gọi POST /orders. Server kiểm tra bàn trống, lưu vào MySQL trong một transaction. Ngay sau khi commit, server đẩy sự kiện ORDER_CREATED qua WebSocket. Web không cần tải lại trang."*
- **Chỉ cho hội đồng:**
  - Web hiện order **OD-0001** trong chưa tới 1 giây, có toast và âm báo, Bàn 05 đổi **đỏ**, tổng **125.000 ₫**.
  - Khung nhật ký có dòng `ORDER_CREATED`.
  - Log server có `[WS] /topic/orders ORDER_CREATED OD-0001 (Bàn 05)`.

### B3 – App thêm món → Web cập nhật tổng tiền (≈1 phút) · Thịnh → Tú
- **Thao tác:** **Thịnh** mở lại Bàn 05 → thêm *Nước suối ×1* → **Gửi**.
- **Nói:** *"Bàn đang có khách nên App gọi POST /orders/{id}/items. Server phát ORDER_ITEMS_ADDED."*
- **Chỉ cho hội đồng:** Web cập nhật tổng thành **135.000 ₫** ngay; nhật ký có `ORDER_ITEMS_ADDED`.
- *(Nếu còn thời gian)* **Thịnh** mở tab Món phụ: **Bánh xèo** bị làm mờ, ghi "Hết món", không bấm + được. Muốn cho thấy server tự kiểm tra thì Nam gọi món 9 bằng Swagger, nhận lỗi 400. Nam nói: *"Server kiểm tra nghiệp vụ, trả 400 với errorCode MENU_ITEM_UNAVAILABLE và message tiếng Việt."*

### B4 – Web thanh toán → App thấy bàn trống (≈1 phút) · Tú → Thịnh
- **Thao tác:** **Tú** chọn order Bàn 05 → chọn **Tiền mặt** → **Thanh toán**.
- **Nói:** *"Chiều ngược lại: thu ngân thanh toán trên Web. Server đóng order, trả bàn trong cùng một transaction, rồi phát ORDER_PAID và TABLE_STATUS_CHANGED. Đây là đồng bộ hai chiều."*
- **Chỉ cho hội đồng:** trên **điện thoại**, Bàn 05 đổi lại **xanh** ngay (màn Bàn 05 tự đóng nếu đang mở); Web gỡ order khỏi danh sách đang phục vụ.
- *(Nếu còn thời gian)* **Tú** bấm thanh toán lại hoặc gọi lại bằng Postman: nhận *"Order OD-0001 đã được thanh toán"* (409).

### B5 – Chịu lỗi: tắt/bật server (≈2 phút) · Nam
- **Chuẩn bị nhanh:** **Thịnh** mở order mới cho **Bàn 08** (1–2 món) để có dữ liệu "đang phục vụ".
- **Thao tác:** **Nam** gõ `docker compose stop backend`. Chờ khoảng 10 giây cho hội đồng thấy trạng thái mất kết nối. Sau đó gõ `docker compose start backend`.
- **Nói:**
  - Lúc tắt: *"Giả lập server sập. App và Web phát hiện mất kết nối và cứ 3 giây thử lại một lần."*
  - Lúc bật: *"Server lên lại, client tự kết nối lại rồi gọi REST để đồng bộ. Dữ liệu nằm trong MySQL nên không mất gì."*
- **Chỉ cho hội đồng:**
  - Khi tắt: App hiện banner *mất kết nối*, chấm trạng thái trên Web chuyển **đỏ**, nhật ký ghi mất kết nối.
  - Khi bật, sau khoảng 5–10 giây: cả hai tự **xanh** lại. **Bàn 08 vẫn đỏ** với đúng order. OD-0001 vẫn ở trạng thái PAID.

### Kết (≈30 giây) · Nam
- **Nói:** *"Tóm lại: một Web Service RESTful Java trả JSON và kết nối MySQL; App và Web cùng dùng API đó; order trên App hiện ngay trên Web nhờ WebSocket đẩy sau khi commit; đồng bộ hai chiều; xử lý tranh chấp bằng khóa dòng; và hệ thống chịu được việc server tắt/bật. Em xin cảm ơn, mời thầy cô đặt câu hỏi."*

---

## 3. Phương án dự phòng

| Sự cố | Làm ngay | Câu nói |
|---|---|---|
| Wi-Fi hoặc router hỏng | Chuyển cả 3 máy sang hotspot điện thoại dự phòng. Lấy IP mới, Thịnh sửa IP trong App (xem 4.3) | *"Em chuyển sang mạng dự phòng, mất khoảng 1 phút."* |
| Điện thoại không gọi được server | 1) Điện thoại mở `http://<IP>:8080/api/v1/health`. 2) Kiểm tra firewall và Wi-Fi. 3) Không kịp sửa thì **Nam đóng vai App bằng Postman** (folder "Luồng demo", bước 3–4) | *"Em dùng Postman gửi đúng request mà App gửi, để chứng minh luồng dữ liệu."* |
| Web Thu ngân lỗi giao diện | Mở `docs/ws-test.html` trên máy Thu ngân hoặc máy server: vẫn thấy sự kiện realtime đến ngay | *"Đây là client WebSocket thứ hai, nhận đúng sự kiện mà Web nhận."* |
| App crash | Mở lại App. Vì dữ liệu nằm trên server, mở lại vẫn đúng trạng thái. Nhân tiện nhấn mạnh điểm này | *"Client không giữ dữ liệu gốc, mở lại là đồng bộ."* |
| Backend không lên | `docker compose logs backend`; `docker compose restart backend`; nặng hơn thì `docker compose up -d --build` | |
| Mọi thứ đều hỏng | Chiếu video demo quay sẵn ở buổi chạy thử (nên quay) + Swagger + Postman trên máy server | |
| Máy chiếu không nhận laptop | Chuẩn bị file slide PDF trên USB | |

**Nên quay sẵn một video** toàn bộ B0–B5 ở buổi chạy thử lần 2 để dùng khi gặp sự cố nặng.

---

## 4. Tra cứu nhanh

### 4.1 Lệnh trên máy Server
```powershell
docker compose ps                         # trạng thái 2 container
docker compose logs -f --tail 20 backend  # log, có dòng [WS]
docker compose stop backend               # B5: tắt server
docker compose start backend              # B5: bật lại
docker compose down -v; docker compose up -d --build   # làm sạch DB (mất hết order)
ipconfig                                  # IP LAN
```

### 4.2 Địa chỉ
| | URL |
|---|---|
| Health | `http://<IP>:8080/api/v1/health` |
| Swagger | `http://<IP>:8080/swagger-ui.html` |
| WebSocket | `ws://<IP>:8080/ws` |
| ws-test | `docs/ws-test.html?server=ws://<IP>:8080/ws` |

### 4.3 Đổi IP gấp
- **Web:** sửa `web/js/config.js` rồi tải lại trang.
- **App:** ở Sơ đồ bàn bấm **Server ⚙** → nhập IP mới → **Kết nối server**. Không cần build lại.

---

## 5. Hỏi đáp – câu hội đồng hay hỏi

**Vì sao đây là hệ phân tán?**
Ba thành phần chạy trên các máy khác nhau, không chia sẻ bộ nhớ, chỉ giao tiếp qua mạng bằng giao thức chuẩn (HTTP/JSON, WebSocket). Server và DB giữ trạng thái chung, client chỉ hiển thị. Hệ thống phải xử lý các vấn đề điển hình của hệ phân tán: đồng thời (2 người cùng ghi), lỗi từng phần (server sập trong khi client vẫn chạy), và đồng bộ trạng thái giữa các nút.

**Vì sao dùng WebSocket mà không chỉ REST?**
REST là mô hình hỏi–đáp: client phải hỏi thì server mới trả. Muốn Web biết ngay có order mới thì phải polling liên tục, vừa trễ vừa tốn tài nguyên. WebSocket giữ một kết nối hai chiều nên server chủ động đẩy được ngay khi có thay đổi. Đo thực tế khoảng 142 ms từ lúc App gửi tới lúc client nhận.

**Vì sao client ghi bằng REST mà không ghi qua WebSocket?**
REST có mã lỗi rõ ràng (400/404/409), dễ kiểm thử bằng Swagger và Postman, và không lưu phiên. WebSocket chỉ dùng cho một việc là thông báo. Tách như vậy thì dù WebSocket rớt, việc ghi dữ liệu vẫn chạy bình thường.

**Hai client có thể thấy dữ liệu khác nhau không?**
Có, trong lúc một client mất kết nối và lỡ sự kiện. Khi kết nối lại, client gọi REST để lấy trạng thái mới nhất. Server luôn là nguồn dữ liệu đúng, nên hệ thống **nhất quán sau cùng** (eventual consistency) ở phía hiển thị, còn dữ liệu gốc trong DB luôn nhất quán nhờ transaction.

**Sự kiện có thể đến client trước khi dữ liệu được lưu không?**
Không. Server chỉ phát sự kiện **sau khi transaction commit** (`@TransactionalEventListener(AFTER_COMMIT)`). Nếu transaction lỗi và rollback thì không có sự kiện nào.

**Hai nhân viên cùng mở một bàn thì sao?**
Server khóa dòng bàn trong transaction (`SELECT … FOR UPDATE`). Người đến sau phải chờ, rồi thấy bàn đã có khách và nhận lỗi 409 `TABLE_OCCUPIED`. Nhóm đã test bằng 2 request song song: đúng một cái thành công.

**Server sập thì sao?**
Client hiện mất kết nối và thử lại mỗi 3 giây. Dữ liệu đã lưu trong MySQL (Docker volume) nên không mất. Khi server lên, client tự kết nối lại và đồng bộ bằng REST. Vừa demo ở B5.

**MySQL sập thì sao?**
Backend vẫn sống. Các API cần DB trả 500 `INTERNAL_ERROR` với message thống nhất (sau khoảng 10 giây chờ kết nối), không lộ lỗi kỹ thuật. Khi MySQL lên lại, connection pool (HikariCP) **tự kết nối lại**, API chạy bình thường ngay mà không phải khởi động lại backend. Nhóm đã thử bằng `docker compose stop mysql` / `start mysql`. Docker có `restart: unless-stopped`. Hướng phát triển là replication MySQL, và cho `/health` kiểm tra cả DB.

**API có tuân thủ RESTful không?**
Có: URL theo tài nguyên (`/tables`, `/orders/{id}/items`), dùng đúng GET/POST, mã HTTP chuẩn (200/201/400/404/409/500), JSON, stateless, có phiên bản `/api/v1`, lọc bằng query `?status=OPEN`.

**Muốn chạy nhiều server để chịu tải thì sao?**
Hiện dùng simple broker trong bộ nhớ của một server. Khi có nhiều instance phía sau load balancer, cần một message broker ngoài (RabbitMQ STOMP relay, Redis Pub/Sub) để sự kiện từ instance này tới được client đang kết nối ở instance khác. REST vốn stateless nên mở rộng ngang được ngay.

**Bảo mật thế nào?**
Đồ án chạy trong LAN và chưa có xác thực, đây là phạm vi đã chốt. Hướng phát triển: JWT cho REST, xác thực khi CONNECT WebSocket, HTTPS/WSS, phân quyền nhân viên và thu ngân.

**Đổi giá món thì order cũ có bị sai không?**
Không. Mỗi dòng món chụp lại `itemName` và `unitPrice` tại thời điểm gọi.

**Kiểm thử thế nào?**
65 test tự động: unit test nghiệp vụ, contract test so JSON với file mẫu, test tích hợp MySQL, test đầu-cuối có STOMP client thật. Thêm Postman 57 kiểm tra, và test thủ công trên 3 thiết bị theo `docs/LAN-TEST.md`.
