# Kiến trúc hệ thống – CS_420 Restaurant

Các sơ đồ viết bằng [Mermaid](https://mermaid.js.org/). GitHub và VS Code (extension *Markdown Preview Mermaid Support*) hiển thị trực tiếp thành hình.

**Ảnh PNG đã xuất sẵn** (dùng cho báo cáo/slide) nằm trong [`img/`](img/):

| Sơ đồ | File |
|---|---|
| Triển khai 3 thiết bị | [`img/1-trien-khai.png`](img/1-trien-khai.png) |
| Phân lớp Back-end | [`img/2-phan-lop.png`](img/2-phan-lop.png) |
| Tuần tự gọi món | [`img/3-tuan-tu-goi-mon.png`](img/3-tuan-tu-goi-mon.png) |
| Tuần tự thanh toán | [`img/4-tuan-tu-thanh-toan.png`](img/4-tuan-tu-thanh-toan.png) |
| Tuần tự kết nối lại | [`img/5-tuan-tu-ket-noi-lai.png`](img/5-tuan-tu-ket-noi-lai.png) |
| Tranh chấp bàn | [`img/6-tranh-chap-ban.png`](img/6-tranh-chap-ban.png) |
| ERD | [`img/7-erd.png`](img/7-erd.png) |

Sửa sơ đồ xong muốn xuất lại ảnh thì dán khối Mermaid vào https://mermaid.live → *Actions* → *PNG/SVG*.

1. [Sơ đồ triển khai (3 thiết bị)](#1-sơ-đồ-triển-khai-3-thiết-bị)
2. [Kiến trúc phân lớp của Back-end](#2-kiến-trúc-phân-lớp-của-back-end)
3. [Tuần tự: App gửi order → Web hiện ngay](#3-tuần-tự-app-gửi-order--web-hiện-ngay)
4. [Tuần tự: Web thanh toán → App thấy bàn trống](#4-tuần-tự-web-thanh-toán--app-thấy-bàn-trống)
5. [Tuần tự: server tắt/bật – client tự kết nối lại](#5-tuần-tự-server-tắtbật--client-tự-kết-nối-lại)
6. [Tranh chấp: 2 nhân viên mở cùng 1 bàn](#6-tranh-chấp-2-nhân-viên-mở-cùng-1-bàn)
7. [ERD – cơ sở dữ liệu](#7-erd--cơ-sở-dữ-liệu)

---

## 1. Sơ đồ triển khai (3 thiết bị)

```mermaid
flowchart LR
    subgraph D1["📱 Thiết bị 1 – Điện thoại nhân viên"]
        APP["App React Native (Expo)<br/>axios + @stomp/stompjs"]
    end

    subgraph D2["💻 Thiết bị 2 – Máy Thu ngân"]
        WEB["Web HTML/CSS/JS<br/>fetch + @stomp/stompjs"]
    end

    subgraph D3["🖥️ Thiết bị 3 – Máy Server (Docker Compose)"]
        direction TB
        subgraph BE["Container cs420-backend · Spring Boot :8080"]
            REST["REST API /api/v1<br/>(JSON)"]
            WS["WebSocket STOMP /ws<br/>broker /topic"]
            SVC["Nghiệp vụ order<br/>@Transactional"]
        end
        DB[("Container cs420-mysql<br/>MySQL 8 · restaurant_db<br/>volume mysql_data")]
    end

    APP -- "HTTP REST: GET /tables, /menu-items<br/>POST /orders, /orders/{id}/items" --> REST
    WEB -- "HTTP REST: GET /orders?status=OPEN<br/>POST /orders/{id}/pay" --> REST
    REST --> SVC
    SVC -- "JPA / JDBC" --> DB
    SVC -.->|sự kiện sau commit| WS
    WS -- "đẩy /topic/orders, /topic/tables" --> APP
    WS -- "đẩy /topic/orders, /topic/tables" --> WEB
```

- Cả 3 thiết bị nằm **cùng một mạng Wi-Fi/LAN**, chỉ giao tiếp qua mạng bằng giao thức chuẩn: HTTP/JSON và WebSocket/STOMP.
- **Server + MySQL là nguồn dữ liệu đúng duy nhất.** Client không giữ trạng thái gốc, chỉ hiển thị.
- **Ghi qua REST, nhận qua WebSocket:** client gửi lệnh bằng REST; server **đẩy** thay đổi tới mọi client bằng WebSocket, client chỉ SUBSCRIBE.

---

## 2. Kiến trúc phân lớp của Back-end

```mermaid
flowchart TB
    C["Client (App / Web / Postman / Swagger)"]
    subgraph SB["Spring Boot application"]
        direction TB
        CFG["config/<br/>CORS · Jackson · OpenAPI · WebSocket"]
        CTRL["controller/<br/>TableController · MenuItemController<br/>OrderController · HealthController"]
        EH["common/<br/>ApiResponse · ErrorCode<br/>BusinessException · GlobalExceptionHandler"]
        DTO["dto/ + mapper/<br/>Request (validation) · Response · Mapper"]
        SVC["service/<br/>TableService · MenuItemService · OrderService"]
        RT["realtime/<br/>OrderChangedEvent · TableStatusChangedEvent<br/>RealtimeEventListener (AFTER_COMMIT)"]
        REPO["repository/<br/>Spring Data JPA · @Lock · @EntityGraph"]
        ENT["domain/<br/>Entity: DiningTable · MenuItem · Order · OrderItem<br/>Enum: TableStatus · OrderStatus · PaymentMethod"]
    end
    DB[("MySQL 8")]
    BROKER["Simple STOMP broker<br/>/topic/orders · /topic/tables"]

    C -- "HTTP JSON" --> CTRL
    CTRL --> DTO
    CTRL --> SVC
    CTRL -.->|lỗi| EH
    SVC --> REPO
    REPO --> ENT
    REPO --> DB
    SVC -- "publishEvent" --> RT
    RT -- "convertAndSend" --> BROKER
    BROKER -- "WebSocket" --> C
```

| Lớp | Trách nhiệm | Không làm |
|---|---|---|
| Controller | Nhận request, `@Valid`, gọi service, bọc `ApiResponse` | Không chứa nghiệp vụ |
| Service | Nghiệp vụ, kiểm tra, transaction, khóa dòng, phát sự kiện | Không biết HTTP |
| Repository | Truy vấn DB (JPQL, khóa, nạp kèm quan hệ) | Không có logic |
| Mapper/DTO | Đổi Entity → JSON đúng hợp đồng | Entity không bao giờ trả thẳng ra ngoài |
| Realtime | Sau commit: nạp lại dữ liệu, đẩy STOMP, ghi log `[WS]` | Không ghi DB |

---

## 3. Tuần tự: App gửi order → Web hiện ngay

```mermaid
sequenceDiagram
    autonumber
    actor NV as Nhân viên
    participant App as App (điện thoại)
    participant API as OrderController
    participant S as OrderService
    participant DB as MySQL
    participant L as RealtimeEventListener
    participant B as STOMP broker
    participant Web as Web Thu ngân

    Note over App,Web: App và Web đã SUBSCRIBE /topic/orders và /topic/tables từ trước
    NV->>App: Chọn Bàn 05, gọi 2 món, bấm Gửi
    App->>API: POST /api/v1/orders {tableId, waiterName, items}
    API->>API: @Valid kiểm tra body (lỗi → 400 VALIDATION_ERROR)
    API->>S: createOrder(request)
    activate S
    S->>DB: BEGIN · SELECT bàn ... FOR UPDATE (khóa dòng bàn)
    alt Bàn đã có khách
        S-->>API: BusinessException TABLE_OCCUPIED
        API-->>App: 409 {success:false, errorCode:"TABLE_OCCUPIED"}
    else Bàn trống
        S->>DB: Kiểm tra món tồn tại và còn bán
        S->>DB: INSERT orders + order_items (chụp tên, giá)
        S->>DB: UPDATE orders.order_code, dining_tables.status = OCCUPIED
        S->>S: publishEvent(ORDER_CREATED), publishEvent(TABLE_STATUS_CHANGED)
        S->>DB: COMMIT
        deactivate S
        API-->>App: 201 {success:true, data: Order}
        Note over L: Chỉ chạy SAU KHI COMMIT thành công
        L->>DB: Nạp lại Order đầy đủ (transaction mới, chỉ đọc)
        L->>B: /topic/orders {type:"ORDER_CREATED", data: Order}
        L->>B: /topic/tables {type:"TABLE_STATUS_CHANGED", data:{tableId:5, status:"OCCUPIED"}}
        B-->>Web: ORDER_CREATED
        B-->>Web: TABLE_STATUS_CHANGED
        B-->>App: (App cũng nhận, cập nhật theo id, không bị lặp)
        Web->>Web: Thêm order vào danh sách, Bàn 05 đổi đỏ, toast + âm báo, ghi nhật ký
    end
```

Đo thực tế trên máy server: từ lúc gửi `POST /orders` tới lúc client WebSocket nhận sự kiện đầu tiên là **khoảng 142 ms**.

---

## 4. Tuần tự: Web thanh toán → App thấy bàn trống

```mermaid
sequenceDiagram
    autonumber
    actor TN as Thu ngân
    participant Web as Web Thu ngân
    participant API as OrderController
    participant S as OrderService
    participant DB as MySQL
    participant L as RealtimeEventListener
    participant B as STOMP broker
    participant App as App (điện thoại)

    TN->>Web: Chọn order Bàn 05, chọn CASH, bấm Thanh toán
    Web->>API: POST /api/v1/orders/7/pay {paymentMethod:"CASH"}
    API->>S: payOrder(7, CASH)
    activate S
    S->>DB: BEGIN · SELECT order ... FOR UPDATE
    alt Order đã PAID
        S-->>API: BusinessException ORDER_ALREADY_PAID
        API-->>Web: 409 {errorCode:"ORDER_ALREADY_PAID"}
    else Order OPEN
        S->>DB: SELECT bàn ... FOR UPDATE
        S->>DB: UPDATE orders: status=PAID, paid_at, payment_method
        S->>DB: UPDATE dining_tables: status=AVAILABLE
        S->>DB: COMMIT
        deactivate S
        API-->>Web: 200 {data: Order status PAID}
        L->>B: /topic/orders ORDER_PAID
        L->>B: /topic/tables TABLE_STATUS_CHANGED {tableId:5, status:"AVAILABLE"}
        B-->>App: ORDER_PAID + TABLE_STATUS_CHANGED
        App->>App: Bàn 05 đổi xanh, đóng màn Chi tiết Bàn 05 nếu đang mở
        B-->>Web: (Web cũng nhận, gỡ order khỏi danh sách đang phục vụ)
    end
```

Đây là **đồng bộ 2 chiều**: ghi ở thiết bị nào thì mọi thiết bị khác đều được server báo ngay.

---

## 5. Tuần tự: server tắt/bật – client tự kết nối lại

```mermaid
sequenceDiagram
    autonumber
    participant C as Client (App / Web)
    participant BE as Backend (container)
    participant DB as MySQL (container + volume)

    C->>BE: WebSocket CONNECT, SUBSCRIBE 2 topic
    Note over BE: docker compose stop backend
    BE--xC: Kết nối đóng
    C->>C: Hiện banner "Mất kết nối – đang kết nối lại…"
    loop Mỗi 3 giây (reconnectDelay: 3000)
        C-xBE: Thử kết nối lại → thất bại
    end
    Note over BE,DB: docker compose start backend · MySQL vẫn chạy, dữ liệu nằm trong volume
    C->>BE: Thử kết nối lại → thành công (onConnect)
    C->>BE: SUBSCRIBE lại 2 topic
    C->>BE: GET /tables (+ GET /orders?status=OPEN trên Web)
    BE->>DB: Đọc trạng thái mới nhất
    BE-->>C: Dữ liệu đầy đủ → giao diện đồng bộ lại
```

Đo thực tế: tắt backend lúc 15:18:28, bật lại lúc 15:18:41, client tự kết nối lại lúc 15:18:49. Order đang mở và các order đã thanh toán **vẫn còn nguyên**.

---

## 6. Tranh chấp: 2 nhân viên mở cùng 1 bàn

```mermaid
sequenceDiagram
    autonumber
    participant A as Nhân viên A
    participant B as Nhân viên B
    participant S as OrderService
    participant DB as MySQL

    par Gần như cùng lúc
        A->>S: POST /orders Bàn 07
    and
        B->>S: POST /orders Bàn 07
    end
    S->>DB: [A] SELECT bàn 07 FOR UPDATE → giữ khóa
    S->>DB: [B] SELECT bàn 07 FOR UPDATE → PHẢI CHỜ
    S->>DB: [A] bàn AVAILABLE → INSERT order, bàn = OCCUPIED, COMMIT (nhả khóa)
    S-->>A: 201 Created
    S->>DB: [B] được khóa, đọc lại bàn 07 → OCCUPIED
    S-->>B: 409 TABLE_OCCUPIED "Bàn 07 đang có khách"
```

Đã kiểm chứng bằng 2 request song song: một request nhận `201`, request còn lại nhận `409`.

---

## 7. ERD – cơ sở dữ liệu

```mermaid
erDiagram
    DINING_TABLES ||--o{ ORDERS : "có"
    ORDERS ||--|{ ORDER_ITEMS : "gồm"
    MENU_ITEMS ||--o{ ORDER_ITEMS : "được gọi trong"

    DINING_TABLES {
        int id PK
        varchar code UK "B01..B10"
        varchar name "Bàn 01"
        varchar area "Tầng 1 | Tầng 2"
        int capacity
        varchar status "AVAILABLE | OCCUPIED"
    }
    MENU_ITEMS {
        int id PK
        varchar name
        varchar category "Món chính | Món phụ | Đồ uống"
        bigint price "VND"
        varchar image_url "nullable"
        boolean available
    }
    ORDERS {
        int id PK
        varchar order_code UK "OD- + id 4 chữ số"
        int table_id FK
        varchar waiter_name
        varchar status "OPEN | PAID"
        varchar note
        bigint total "VND"
        varchar payment_method "CASH | TRANSFER, nullable"
        datetime created_at
        datetime paid_at "nullable"
    }
    ORDER_ITEMS {
        int id PK
        int order_id FK
        int menu_item_id FK
        varchar item_name "chụp lại lúc gọi"
        bigint unit_price "chụp lại lúc gọi"
        int quantity "1..50"
        varchar note
        datetime created_at
    }
```

- InnoDB, `utf8mb4`, giờ `Asia/Ho_Chi_Minh`. Lược đồ ở `backend/src/main/resources/schema.sql`, dữ liệu mẫu ở `data.sql`.
- Mỗi bàn có **tối đa 1 order `OPEN`**. Quy tắc này do service bảo đảm bằng khóa dòng bàn, kết hợp `dining_tables.status`.
- `order_items` lưu lại `item_name` và `unit_price` tại thời điểm gọi, nên đổi giá menu sau này không làm sai hóa đơn cũ.
