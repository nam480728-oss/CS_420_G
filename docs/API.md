# API Contract – CS_420 Restaurant (v1.0)

> **Hợp đồng bất biến.** App (Thịnh) và Web (Tú) code theo đúng file này. Cần đổi field, URL hay mã lỗi thì báo Nam. Mọi thay đổi được ghi ở [`CHANGELOG-API.md`](CHANGELOG-API.md).

> ⚠️ **Lưu ý về id:** JSON ví dụ trên Trello và trong file PDF kế hoạch dùng **id minh họa** (ví dụ `menuItemId: 11` là "Phở bò tái"). Những id đó **không đúng** dữ liệu thật. **Dữ liệu chuẩn là bảng ở mục 9 của file này và các file trong [`docs/mock/`](mock/)** (ví dụ "Phở bò tái" có id **1**, "Trà chanh" có id **11**).

## Mục lục
1. [Giới thiệu và base URL](#1-giới-thiệu-và-base-url)
2. [Khung response chuẩn](#2-khung-response-chuẩn)
3. [Mã lỗi](#3-mã-lỗi)
4. [Định dạng dữ liệu](#4-định-dạng-dữ-liệu)
5. [Object dùng chung](#5-object-dùng-chung)
6. [REST API (8 endpoint)](#6-rest-api)
7. [WebSocket STOMP](#7-websocket-stomp)
8. [Luồng demo](#8-luồng-demo)
9. [Dữ liệu mẫu chuẩn](#9-dữ-liệu-mẫu-chuẩn)
10. [Mock JSON](#10-mock-json)

---

## 1. Giới thiệu và base URL

Back-end là RESTful Web Service Java Spring Boot kết nối MySQL. Đây là **nguồn dữ liệu đúng duy nhất**:
- Client **chỉ ghi dữ liệu qua REST**.
- Server **đẩy** sự kiện qua WebSocket STOMP, client **chỉ SUBSCRIBE**.

| | Giá trị |
|---|---|
| REST base URL | `http://<IP-LAN>:8080/api/v1` |
| WebSocket URL | `ws://<IP-LAN>:8080/ws` |
| Swagger UI | `http://<IP-LAN>:8080/swagger-ui.html` |
| Content-Type | `application/json; charset=UTF-8` |
| Xác thực | Không có |

### Cấu hình ở client (App và Web đặt tên giống nhau)
```js
API_BASE_URL = "http://<IP-LAN>:8080/api/v1"
WS_URL       = "ws://<IP-LAN>:8080/ws"
USE_MOCK     = true     // false khi Nam báo API xong
WAITERS      = ["Nam", "Thịnh", "Tú", "Nhân viên 4"]   // chỉ App dùng
```
- Web: `web/js/config.js`. App: `mobile/src/config.js`.

### Cách đổi IP LAN
1. Trên **máy server** lấy IP LAN:
   - Windows: `ipconfig` → dòng `IPv4 Address` của card Wi-Fi (ví dụ `192.168.1.23`).
   - macOS: `ipconfig getifaddr en0`.
   - Linux: `hostname -I`.
2. Thay `<IP-LAN>` trong `API_BASE_URL` và `WS_URL` bằng IP đó.
3. Thử trên trình duyệt của thiết bị client: `http://<IP-LAN>:8080/api/v1/health` phải ra JSON.
4. **Điện thoại không dùng `localhost`** (localhost trên điện thoại là chính điện thoại). Web chạy cùng máy server thì dùng được `localhost`.
5. Không gọi được thì kiểm tra: cùng Wi-Fi chưa, firewall máy server đã mở cổng 8080 chưa.

CORS đã mở cho mọi origin với `/api/**` (GET, POST, OPTIONS). Web chạy Live Server cổng 5500 gọi được bình thường.

---

## 2. Khung response chuẩn

**Mọi** API REST đều trả về đúng khung này, kể cả khi lỗi:

```json
{ "success": true,  "message": "OK", "errorCode": null, "data": { } }
```
```json
{ "success": false, "message": "Bàn 05 đang có khách", "errorCode": "TABLE_OCCUPIED", "data": null }
```

| Field | Kiểu | Ý nghĩa |
|---|---|---|
| `success` | boolean | `true` nếu thành công |
| `message` | string | Thông báo tiếng Việt, **hiển thị được cho người dùng** (toast/alert) |
| `errorCode` | string \| null | `null` khi thành công; mã lỗi ở mục 3 khi thất bại. **Client rẽ nhánh theo field này, không theo `message`** |
| `data` | object \| array \| null | Dữ liệu; `null` khi lỗi |

4 field này **luôn có mặt**.

**Mã HTTP:**

| HTTP | Khi nào |
|---|---|
| `200` | Thành công |
| `201` | Tạo mới thành công (chỉ `POST /orders`) |
| `400` | Dữ liệu gửi lên sai |
| `404` | Không tìm thấy tài nguyên (bàn, món, order, URL) |
| `409` | Xung đột nghiệp vụ |
| `500` | Lỗi server |

> Với axios: response 4xx/5xx sẽ nhảy vào `catch`, đọc body ở `error.response.data` (vẫn là khung chuẩn). Không có `error.response` nghĩa là **mất mạng / server tắt**.

---

## 3. Mã lỗi

| errorCode | HTTP | Khi nào | message mẫu |
|---|---|---|---|
| `VALIDATION_ERROR` | 400 | Body/param sai, thiếu field, JSON hỏng, quantity ≤ 0, items rỗng, `status` không hợp lệ | "Dữ liệu không hợp lệ: items không được rỗng" |
| `NOT_FOUND` | 404 | Không có bàn / món / order theo id, hoặc URL không tồn tại | "Không tìm thấy order 99" |
| `TABLE_OCCUPIED` | 409 | Mở order cho bàn đã có order OPEN | "Bàn 05 đang có khách" |
| `MENU_ITEM_UNAVAILABLE` | 400 | Gọi món có `available=false` | "Món Bánh xèo đã hết" |
| `ORDER_NOT_OPEN` | 409 | Thêm món vào order đã thanh toán | "Order OD-0007 đã đóng" |
| `ORDER_ALREADY_PAID` | 409 | Thanh toán lại order đã PAID | "Order OD-0007 đã được thanh toán" |
| `INTERNAL_ERROR` | 500 | Lỗi không lường trước | "Lỗi hệ thống, vui lòng thử lại" |

Với `VALIDATION_ERROR`, `message` có dạng `"Dữ liệu không hợp lệ: <field> <lý do>"`. Nếu nhiều field sai thì nối bằng `"; "`.

---

## 4. Định dạng dữ liệu

| Loại | Quy ước | Ví dụ |
|---|---|---|
| Tên field | camelCase tiếng Anh | `waiterName`, `unitPrice` |
| Khóa chính | `id`, số nguyên | `"id": 5` |
| Enum | Chuỗi IN HOA | `"OPEN"`, `"CASH"` |
| Tiền | Số nguyên VND, không có phần thập phân | `125000` → client hiển thị `125.000 ₫` |
| Thời gian | Giờ Việt Nam (UTC+7), `yyyy-MM-ddTHH:mm:ss`, **không mili-giây, không múi giờ** | `"2026-12-02T11:02:10"` |
| Chuỗi | UTF-8, tiếng Việt có dấu | `"Bàn 05"` |

**Enum:**

| Enum | Giá trị | Hiển thị gợi ý |
|---|---|---|
| Trạng thái bàn `status` | `AVAILABLE` | Trống – màu `#16A34A` |
| | `OCCUPIED` | Có khách – màu `#DC2626` |
| Trạng thái order `status` | `OPEN` | Đang phục vụ |
| | `PAID` | Đã thanh toán |
| Thanh toán `paymentMethod` | `CASH` | Tiền mặt |
| | `TRANSFER` | Chuyển khoản |

**Field luôn có mặt kể cả khi `null`:** `currentOrder`, `paidAt`, `paymentMethod`, `errorCode`, `imageUrl`, `data`. Field `note` khi không có ghi chú là chuỗi rỗng `""`.

Theme gợi ý cho App/Web: màu chính `#C2410C`, nền `#F9FAFB`, font *Be Vietnam Pro*.

---

## 5. Object dùng chung

### 5.1 Table (bàn)
```json
{ "id": 5, "code": "B05", "name": "Bàn 05", "area": "Tầng 1", "capacity": 4,
  "status": "OCCUPIED",
  "currentOrder": { "id": 7, "orderCode": "OD-0007", "itemCount": 3,
                    "total": 125000, "createdAt": "2026-12-02T11:02:10" } }
```
| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | int | |
| `code` | string | `B01`..`B10` |
| `name` | string | `"Bàn 01"` |
| `area` | string | `"Tầng 1"` \| `"Tầng 2"` (dùng để nhóm bàn) |
| `capacity` | int | Số chỗ ngồi |
| `status` | enum | `AVAILABLE` \| `OCCUPIED` |
| `currentOrder` | object \| null | Order `OPEN` của bàn. Bàn trống thì `null` |
| `currentOrder.itemCount` | int | **Tổng quantity** của các dòng món |
| `currentOrder.total` | long | Tổng tiền |

### 5.2 MenuItem (món)
```json
{ "id": 1, "name": "Phở bò tái", "category": "Món chính", "price": 55000, "imageUrl": null, "available": true }
```
| Field | Kiểu | Ghi chú |
|---|---|---|
| `category` | string | `"Món chính"` \| `"Món phụ"` \| `"Đồ uống"` (dùng làm tab) |
| `price` | long | VND |
| `imageUrl` | string \| null | Hiện tất cả là `null`, client hiện ảnh mặc định |
| `available` | boolean | `false` = hết món, client làm mờ và không cho chọn |

### 5.3 Order (dùng chung cho mọi API order **và** `data` của sự kiện WebSocket order)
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
| Field | Kiểu | Ghi chú |
|---|---|---|
| `orderCode` | string | `"OD-"` + id 4 chữ số |
| `status` | enum | `OPEN` \| `PAID` |
| `table` | object | `{id, code, name}` |
| `waiterName` | string | Tên nhân viên chọn ở App |
| `note` | string | Ghi chú chung của order, `""` nếu không có |
| `items` | array | Các dòng món, sắp theo `id` tăng dần |
| `items[].menuItemId` | int | id món trong menu |
| `items[].itemName` | string | Tên món **chụp lại lúc gọi** |
| `items[].unitPrice` | long | Giá **chụp lại lúc gọi** |
| `items[].lineTotal` | long | `unitPrice × quantity` |
| `items[].createdAt` | datetime | Lúc dòng món được thêm |
| `itemCount` | int | Tổng `quantity` |
| `total` | long | Tổng `lineTotal` |
| `paymentMethod` | enum \| null | `CASH` \| `TRANSFER`, `null` khi chưa thanh toán |
| `createdAt` | datetime | Lúc mở order |
| `paidAt` | datetime \| null | Lúc thanh toán, `null` khi chưa thanh toán |

> Mỗi lần thêm món tạo **dòng mới**, không gộp với dòng cũ (kể cả cùng món). Ví dụ gọi thêm 1 Phở bò tái thì sẽ có 2 dòng Phở bò tái.

---

## 6. REST API

| # | Method | Endpoint | Mô tả | Dùng bởi |
|---|---|---|---|---|
| 1 | GET | [`/tables`](#61-get-tables) | Danh sách bàn kèm order đang mở | App, Web |
| 2 | GET | [`/menu-items`](#62-get-menu-items) | Danh sách món | App |
| 3 | GET | [`/health`](#63-get-health) | Kiểm tra server sống | App, Web |
| 4 | POST | [`/orders`](#64-post-orders) | Mở order cho bàn trống | App |
| 5 | POST | [`/orders/{id}/items`](#65-post-ordersiditems) | Thêm món vào order OPEN | App |
| 6 | GET | [`/orders/{id}`](#66-get-ordersid) | Chi tiết order | App, Web |
| 7 | GET | [`/orders?status=OPEN`](#67-get-ordersstatus) | Danh sách order theo trạng thái | Web |
| 8 | POST | [`/orders/{id}/pay`](#68-post-ordersidpay) | Thanh toán, đóng order, trả bàn | Web |

Tất cả URL ở dưới đều nối sau base `http://<IP-LAN>:8080/api/v1`.

### 6.1 `GET /tables`
Danh sách 10 bàn, **sắp theo `code`**. Mỗi bàn có `currentOrder` là order `OPEN` của bàn đó (hoặc `null`).

**Response 200** – xem đầy đủ ở [`mock/tables.json`](mock/tables.json):
```json
{ "success": true, "message": "OK", "errorCode": null,
  "data": [
    { "id": 1, "code": "B01", "name": "Bàn 01", "area": "Tầng 1", "capacity": 2,
      "status": "AVAILABLE", "currentOrder": null },
    { "id": 5, "code": "B05", "name": "Bàn 05", "area": "Tầng 1", "capacity": 4,
      "status": "OCCUPIED",
      "currentOrder": { "id": 7, "orderCode": "OD-0007", "itemCount": 3,
                        "total": 125000, "createdAt": "2026-12-02T11:02:10" } }
  ] }
```
**Lỗi:** `500 INTERNAL_ERROR`.

### 6.2 `GET /menu-items`
Danh sách 30 món, sắp theo category (**Món chính → Món phụ → Đồ uống**) rồi theo `id`.

**Response 200** – xem [`mock/menu-items.json`](mock/menu-items.json):
```json
{ "success": true, "message": "OK", "errorCode": null,
  "data": [
    { "id": 1, "name": "Phở bò tái", "category": "Món chính", "price": 55000, "imageUrl": null, "available": true },
    { "id": 9, "name": "Bánh xèo", "category": "Món phụ", "price": 40000, "imageUrl": null, "available": false }
  ] }
```
**Lỗi:** `500 INTERNAL_ERROR`.

### 6.3 `GET /health`
Dùng để kiểm tra kết nối (ví dụ màn hình cài đặt IP, hoặc trước khi tải dữ liệu).

**Response 200:**
```json
{ "success": true, "message": "OK", "errorCode": null,
  "data": { "status": "UP", "serverTime": "2026-12-02T11:02:10" } }
```

### 6.4 `POST /orders`
Mở order mới cho **bàn trống** (App dùng khi bàn `AVAILABLE`).

**Request body:**
```json
{ "tableId": 5, "waiterName": "Thịnh", "note": "",
  "items": [
    { "menuItemId": 1, "quantity": 2, "note": "ít hành" },
    { "menuItemId": 11, "quantity": 1, "note": "" } ] }
```
| Field | Bắt buộc | Ràng buộc |
|---|---|---|
| `tableId` | ✔ | id bàn |
| `waiterName` | ✔ | Không rỗng, tối đa 50 ký tự |
| `note` | | Tối đa 255 ký tự. Bỏ trống hoặc `null` thì lưu `""` |
| `items` | ✔ | Từ 1 đến 30 phần tử |
| `items[].menuItemId` | ✔ | id món |
| `items[].quantity` | ✔ | Từ 1 đến 50 |
| `items[].note` | | Tối đa 255 ký tự. Bỏ trống hoặc `null` thì lưu `""` |

**Response 201** – Order vừa tạo (status `OPEN`):
```json
{ "success": true, "message": "Đã mở order OD-0007 cho Bàn 05", "errorCode": null,
  "data": { "id": 7, "orderCode": "OD-0007", "status": "OPEN", "...": "Order đầy đủ như mục 5.3" } }
```

**Thứ tự kiểm tra** (gặp lỗi đầu tiên thì dừng):
1. Body hợp lệ, không thì `400 VALIDATION_ERROR`.
2. Bàn tồn tại, không thì `404 NOT_FOUND` – "Không tìm thấy bàn 99".
3. Server **khóa dòng bàn** trong transaction. Hai nhân viên mở cùng một bàn cùng lúc thì người sau nhận 409.
4. Bàn `AVAILABLE`, không thì `409 TABLE_OCCUPIED` – "Bàn 05 đang có khách" (xem [`mock/error-table-occupied.json`](mock/error-table-occupied.json)).
5. Từng món tồn tại, không thì `404 NOT_FOUND` – "Không tìm thấy món 99". Món phải `available=true`, không thì `400 MENU_ITEM_UNAVAILABLE` – "Món Bánh xèo đã hết".

**Khi thành công** (1 transaction): lưu order + các dòng món (chụp tên và giá), tính `total`, bàn chuyển `OCCUPIED`. **Sau khi commit**, server phát `ORDER_CREATED` lên `/topic/orders` và `TABLE_STATUS_CHANGED` (`OCCUPIED`) lên `/topic/tables`.

> **Gợi ý cho App khi nhận 409 `TABLE_OCCUPIED`:** báo "Bàn vừa có người mở", gọi lại `GET /tables`, rồi dùng `currentOrder.id` để thêm món bằng API 6.5.

### 6.5 `POST /orders/{id}/items`
Thêm món vào order đang `OPEN` (App dùng khi bàn `OCCUPIED`, lấy `id` từ `currentOrder.id`).

**Request body:**
```json
{ "items": [ { "menuItemId": 11, "quantity": 1, "note": "" } ] }
```
Ràng buộc của `items` giống mục 6.4.

**Response 200** – Order **đầy đủ sau khi thêm**:
```json
{ "success": true, "message": "Đã thêm món vào order OD-0007", "errorCode": null,
  "data": { "id": 7, "orderCode": "OD-0007", "status": "OPEN", "...": "Order đầy đủ, total đã cập nhật" } }
```

**Lỗi:**
| HTTP | errorCode | Khi nào |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Body sai, `id` không phải số |
| 404 | `NOT_FOUND` | Không có order / không có món |
| 409 | `ORDER_NOT_OPEN` | Order đã thanh toán – "Order OD-0007 đã đóng" |
| 400 | `MENU_ITEM_UNAVAILABLE` | Món đã hết |

**Sau khi commit**, server phát `ORDER_ITEMS_ADDED` lên `/topic/orders` (bàn không đổi trạng thái nên không có `TABLE_STATUS_CHANGED`).

### 6.6 `GET /orders/{id}`
Chi tiết 1 order (OPEN hoặc PAID).

**Response 200** – xem [`mock/order.json`](mock/order.json):
```json
{ "success": true, "message": "OK", "errorCode": null, "data": { "...": "Order đầy đủ như mục 5.3" } }
```
**Lỗi:** `404 NOT_FOUND` – "Không tìm thấy order 99"; `400 VALIDATION_ERROR` nếu `id` không phải số.

### 6.7 `GET /orders?status=`
Danh sách order theo trạng thái. Web dùng `GET /orders?status=OPEN` để hiện danh sách đang phục vụ.

| Query | Bắt buộc | Giá trị |
|---|---|---|
| `status` | Không | `OPEN` \| `PAID` (IN HOA). Bỏ trống thì trả tất cả |

Danh sách **sắp theo `createdAt` tăng dần** (order cũ nhất lên đầu). Mỗi phần tử là Order đầy đủ.

**Response 200** – xem [`mock/orders-open.json`](mock/orders-open.json):
```json
{ "success": true, "message": "OK", "errorCode": null,
  "data": [ { "id": 7, "orderCode": "OD-0007", "...": "..." },
            { "id": 8, "orderCode": "OD-0008", "...": "..." } ] }
```
Không có order nào thì `data` là mảng rỗng `[]`.

**Lỗi:** `400 VALIDATION_ERROR` nếu `status` không hợp lệ (ví dụ `?status=XYZ`).

### 6.8 `POST /orders/{id}/pay`
Thanh toán, đóng order và trả bàn (Web Thu ngân dùng).

**Request body:**
```json
{ "paymentMethod": "CASH" }
```
| Field | Bắt buộc | Giá trị |
|---|---|---|
| `paymentMethod` | ✔ | `CASH` \| `TRANSFER` |

**Response 200** – Order với `status: "PAID"`, có `paymentMethod` và `paidAt`:
```json
{ "success": true, "message": "Đã thanh toán order OD-0007", "errorCode": null,
  "data": { "id": 7, "orderCode": "OD-0007", "status": "PAID", "paymentMethod": "CASH",
            "paidAt": "2026-12-02T11:45:00", "...": "Order đầy đủ" } }
```

**Lỗi:**
| HTTP | errorCode | Khi nào |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Thiếu hoặc sai `paymentMethod` |
| 404 | `NOT_FOUND` | Không có order |
| 409 | `ORDER_ALREADY_PAID` | Order đã thanh toán – "Order OD-0007 đã được thanh toán" |

**Khi thành công** (1 transaction): order chuyển `PAID`, ghi `paidAt` và `paymentMethod`, bàn chuyển `AVAILABLE`. **Sau khi commit**, server phát `ORDER_PAID` lên `/topic/orders` và `TABLE_STATUS_CHANGED` (`AVAILABLE`) lên `/topic/tables`.

> `message` khi thành công chỉ để hiển thị, có thể thay đổi câu chữ. Client **không** so sánh chuỗi `message`.

---

## 7. WebSocket STOMP

| | Giá trị |
|---|---|
| Endpoint | `ws://<IP-LAN>:8080/ws` – WebSocket thuần, **không SockJS** |
| Broker | Simple broker, prefix `/topic` |
| Application prefix | `/app` (không dùng – client không gửi gì lên) |
| Xác thực | Không có |
| Client | **Chỉ SUBSCRIBE** `/topic/orders` và `/topic/tables` |

### 7.1 Khung message
Body của mỗi STOMP MESSAGE là JSON:
```json
{ "type": "ORDER_CREATED", "timestamp": "2026-12-02T11:20:05", "data": { } }
```
`timestamp` là lúc server phát sự kiện.

### 7.2 Topic và sự kiện

| Topic | type | data | Phát khi |
|---|---|---|---|
| `/topic/orders` | `ORDER_CREATED` | Order đầy đủ (mục 5.3) | `POST /orders` thành công |
| `/topic/orders` | `ORDER_ITEMS_ADDED` | Order đầy đủ (sau khi thêm) | `POST /orders/{id}/items` thành công |
| `/topic/orders` | `ORDER_PAID` | Order đầy đủ (status `PAID`) | `POST /orders/{id}/pay` thành công |
| `/topic/tables` | `TABLE_STATUS_CHANGED` | `{ "tableId": 5, "status": "OCCUPIED" }` | Bàn đổi trạng thái (mở order, thanh toán) |

Mẫu: [`mock/ws-order-created.json`](mock/ws-order-created.json), [`mock/ws-order-paid.json`](mock/ws-order-paid.json), [`mock/ws-table-status-changed.json`](mock/ws-table-status-changed.json).

- Server **chỉ phát sau khi transaction commit**, nên client nhận được sự kiện thì dữ liệu chắc chắn đã có trong DB.
- Hai topic là hai kênh riêng: client **không nên dựa vào thứ tự** giữa `ORDER_CREATED` và `TABLE_STATUS_CHANGED`. Mỗi sự kiện tự đủ thông tin để cập nhật giao diện.
- Người gọi REST cũng nhận được sự kiện của chính mình. Xử lý sao cho nhận lại không bị lặp (cập nhật theo `id`, không cộng dồn).
- Server log mỗi lần phát, ví dụ: `[WS] /topic/orders ORDER_CREATED OD-0009 (Bàn 03)`.

### 7.3 Cấu hình client (bắt buộc)

**Web (`@stomp/stompjs` qua CDN):**
```html
<script src="https://cdn.jsdelivr.net/npm/@stomp/stompjs@7/bundles/stomp.umd.min.js"></script>
<script>
  const client = new StompJs.Client({
    brokerURL: WS_URL,            // ws://<IP-LAN>:8080/ws
    reconnectDelay: 3000,         // tự kết nối lại mỗi 3 giây
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    onConnect: () => {
      client.subscribe('/topic/orders', (msg) => handleOrderEvent(JSON.parse(msg.body)));
      client.subscribe('/topic/tables', (msg) => handleTableEvent(JSON.parse(msg.body)));
      reloadAllViaRest();         // kết nối (lại) xong thì gọi lại REST để đồng bộ
    },
    onWebSocketClose: () => showDisconnected(),
  });
  client.activate();
</script>
```

**App React Native (`@stomp/stompjs`)** – thêm 2 cờ bắt buộc cho RN:
```js
import { Client } from '@stomp/stompjs';
const client = new Client({
  brokerURL: WS_URL,
  reconnectDelay: 3000,
  forceBinaryWSFrames: true,          // bắt buộc trên React Native
  appendMissingNULLonIncoming: true,  // bắt buộc trên React Native
  onConnect: () => { /* subscribe 2 topic + gọi lại GET /tables */ },
  onWebSocketClose: () => { /* hiện banner mất kết nối */ },
});
client.activate();
```
> Nếu RN báo thiếu `TextEncoder`, cài `text-encoding` và import ở `App.js`.

### 7.4 Trang test WebSocket
Mở [`docs/ws-test.html`](ws-test.html) bằng trình duyệt (double-click hoặc Live Server), nhập `ws://<IP-LAN>:8080/ws`, bấm **Kết nối**. Trang subscribe cả 2 topic và in mọi sự kiện kèm giờ, tự kết nối lại sau 3 giây. Có thể truyền sẵn địa chỉ: `ws-test.html?server=ws://192.168.1.23:8080/ws`. Dùng để kiểm tra server có phát sự kiện không, trước khi nghi ngờ code App/Web.

**Quy tắc đồng bộ:** mỗi lần `onConnect` (lần đầu và mỗi lần kết nối lại) client gọi lại REST (`GET /tables`, Web thêm `GET /orders?status=OPEN`) để lấy trạng thái mới nhất. Trong lúc mất kết nối, client có thể đã bỏ lỡ sự kiện; **server luôn là nguồn dữ liệu đúng**.

---

## 8. Luồng demo

| Bước | Ai làm | REST | Sự kiện WS | Kết quả mong đợi |
|---|---|---|---|---|
| 1 | Swagger | `GET /tables` | – | Thấy JSON 10 bàn |
| 2 | App: Bàn 05 gọi 2 món | `POST /orders` → 201 | `ORDER_CREATED` + `TABLE_STATUS_CHANGED(5, OCCUPIED)` | Web hiện order mới < 1 giây, Bàn 05 đổi đỏ |
| 3 | App: thêm 1 món Bàn 05 | `POST /orders/{id}/items` → 200 | `ORDER_ITEMS_ADDED` | Web cập nhật tổng tiền |
| 4 | Web: thanh toán Bàn 05 | `POST /orders/{id}/pay` → 200 | `ORDER_PAID` + `TABLE_STATUS_CHANGED(5, AVAILABLE)` | App thấy Bàn 05 trống lại |
| 5 | `docker compose stop backend` rồi `start` | – | – | App và Web báo mất kết nối, tự kết nối lại, gọi lại REST, dữ liệu còn nguyên |

Thêm các ca lỗi để demo: mở lại Bàn 05 khi đang có khách → `409 TABLE_OCCUPIED`; gọi Bánh xèo (id 9) → `400 MENU_ITEM_UNAVAILABLE`; thanh toán lần 2 → `409 ORDER_ALREADY_PAID`.

---

## 9. Dữ liệu mẫu chuẩn

Đây là dữ liệu có sẵn trong DB khi server khởi động (không có order nào, mọi bàn `AVAILABLE`).

**10 bàn**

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

**30 món** (`imageUrl = null`)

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
| 16 | Bún riêu cua | Món chính | 45000 | true |
| 17 | Hủ tiếu Nam Vang | Món chính | 50000 | true |
| 18 | Bánh canh ghẹ | Món chính | 60000 | true |
| 19 | Cơm chiên hải sản | Món chính | 60000 | true |
| 20 | Bò lúc lắc khoai tây | Món chính | 95000 | true |
| 21 | Nem nướng Nha Trang | Món phụ | 45000 | true |
| 22 | Gỏi ngó sen tôm thịt | Món phụ | 55000 | true |
| 23 | Đậu hũ chiên giòn | Món phụ | 25000 | true |
| 24 | Khoai tây chiên | Món phụ | 30000 | true |
| 25 | Canh chua cá lóc | Món phụ | 55000 | true |
| 26 | Sinh tố bơ | Đồ uống | 40000 | true |
| 27 | Nước dừa tươi | Đồ uống | 30000 | true |
| 28 | Trà sữa trân châu | Đồ uống | 35000 | true |
| 29 | Coca-Cola | Đồ uống | 15000 | true |
| 30 | Trà đá | Đồ uống | 5000 | true |

---

## 10. Mock JSON

Thư mục [`docs/mock/`](mock/) dùng khi `USE_MOCK = true`. File REST là **nguyên response** (có đủ khung `success/message/errorCode/data`). File `ws-*` là **nguyên body message STOMP** `{type, timestamp, data}`.

| File | Tương ứng | Nội dung |
|---|---|---|
| `tables.json` | `GET /tables` | 10 bàn; Bàn 05 (OD-0007) và Bàn 08 (OD-0008) có khách |
| `menu-items.json` | `GET /menu-items` | 30 món, Bánh xèo hết |
| `order.json` | `GET /orders/7` | Chi tiết OD-0007 (Bàn 05, 125.000 ₫) |
| `orders-open.json` | `GET /orders?status=OPEN` | [OD-0007, OD-0008] |
| `ws-order-created.json` | `/topic/orders` | `ORDER_CREATED` OD-0009, Bàn 03, 80.000 ₫ |
| `ws-order-paid.json` | `/topic/orders` | `ORDER_PAID` OD-0007, CASH, 11:45:00 |
| `ws-table-status-changed.json` | `/topic/tables` | Bàn 03 → `OCCUPIED` |
| `error-table-occupied.json` | `POST /orders` lỗi 409 | Mở order cho Bàn 05 khi đang có khách |

Dữ liệu mock khớp với dữ liệu mẫu ở mục 9, nên khi đổi `USE_MOCK = false` giao diện không bị vỡ. Lưu ý: DB thật ban đầu **không có order**, mọi bàn đều trống; Bàn 05 và Bàn 08 có khách chỉ là kịch bản trong mock.
