# KICKOFF – Sprint 30/11 → 06/12/2026

## 1. Tin nhắn gửi nhóm (copy nguyên văn)

```
🚀 KICKOFF ĐỒ ÁN CS_420 – bắt đầu từ hôm nay (T2 30/11)

📦 Repo: https://github.com/nam480728-oss/CS_420_G
📋 Trello: https://trello.com/b/VQPpFWGg
📘 API: https://github.com/nam480728-oss/CS_420_G/blob/develop/docs/API.md
📏 Quy ước: https://github.com/nam480728-oss/CS_420_G/blob/develop/docs/CONVENTIONS.md
🧪 Mock JSON: docs/mock/ (8 file)

👉 Hôm nay:
• Thịnh: APP-01 – khởi tạo Expo + navigation, config.js, api.js, copy mock
• Tú: WEB-01 – khung index.html + layout 3 vùng, config.js, api.js, mock
• Cả 2 để USE_MOCK = true, chưa cần chờ backend

⚙️ Tên config 2 bên đặt GIỐNG NHAU:
API_BASE_URL, WS_URL, USE_MOCK (App thêm WAITERS)

🌿 Bắt đầu làm:
git clone https://github.com/nam480728-oss/CS_420_G.git
cd CS_420_G
git checkout develop && git pull
git checkout -b feature/APP-01-init   (Tú: feature/WEB-01-init)

⏰ Hạn APP-01 / WEB-01: 23:59 tối nay, tạo PR vào develop
🔥 Lõi demo (App gửi order → Web hiện ngay) phải xong TỐI T4 02/12
🗣 Họp 15 phút mỗi tối lúc ___h___

⚠️ Mỗi người chỉ sửa thư mục của mình (mobile/ – Thịnh, web/ – Tú).
Thấy API chưa hợp lý thì nhắn mình, đừng tự đổi field nha 🙏
```

## 2. Checklist cho Nam (làm tay)

- [ ] Mời Thịnh và Tú vào repo GitHub: *Settings → Collaborators → Add people*.
- [ ] Mời Thịnh và Tú vào board Trello: https://trello.com/b/VQPpFWGg → *Share*.
- [ ] (Tùy chọn) Bật bảo vệ nhánh `main` và `develop`: *Settings → Branches → Add branch ruleset*, bật "Require a pull request before merging".
- [ ] Đính kèm PDF kế hoạch vào card "📄 Kế hoạch dự án" trên Trello.
- [ ] Chốt giờ họp tối, điền vào tin nhắn ở mục 1 trước khi gửi.
- [ ] Gửi tin nhắn kickoff vào nhóm.

## 3. Nội dung họp kickoff 15 phút

| Phút | Nội dung |
|---|---|
| 0–2 | Mục tiêu: chứng minh **hệ phân tán** – 3 thiết bị phối hợp qua mạng. App order → Server Java → Web thu ngân thấy ngay. Không làm đăng nhập, bếp, CRUD, báo cáo. |
| 2–5 | **Khung response** `{success, message, errorCode, data}` và bảng `errorCode`. Client rẽ nhánh theo `errorCode`, hiện `message`. |
| 5–8 | **8 API:** `GET /tables`, `GET /menu-items`, `GET /health`, `POST /orders`, `POST /orders/{id}/items`, `GET /orders/{id}`, `GET /orders?status=OPEN`, `POST /orders/{id}/pay`. Mở `docs/mock/` cho 2 bạn xem. |
| 8–10 | **4 sự kiện WS:** `ORDER_CREATED`, `ORDER_ITEMS_ADDED`, `ORDER_PAID` trên `/topic/orders`; `TABLE_STATUS_CHANGED` trên `/topic/tables`. Client chỉ subscribe, `reconnectDelay: 3000`, kết nối lại thì gọi lại REST. RN thêm `forceBinaryWSFrames`, `appendMissingNULLonIncoming`. |
| 10–11 | **Tên config:** `API_BASE_URL`, `WS_URL`, `USE_MOCK`, `WAITERS = ["Nam", "Thịnh", "Tú", "Nhân viên 4"]`. Điện thoại dùng IP LAN, không dùng localhost. |
| 11–13 | **Hôm nay ai làm gì:** Nam – BE-01 (Spring Boot + MySQL). Thịnh – APP-01. Tú – WEB-01. Mai (T3): App và Web đọc bàn + menu từ API thật. |
| 13–14 | **Quy trình PR:** nhánh `feature/<MÃ>-<tên>` từ `develop` → push trước 22:00 → PR vào `develop` theo template → Nam review, merge. |
| 14–15 | **Câu hỏi cần Thịnh và Tú xác nhận** (xong thì tick checklist card **COM-00** trên Trello): |

**Câu hỏi xác nhận:**
- [ ] Đã clone repo, checkout `develop`, mở được `docs/API.md` và `docs/mock/`?
- [ ] Đồng ý tên config `API_BASE_URL`, `WS_URL`, `USE_MOCK` (và `WAITERS` cho App)?
- [ ] Hiểu khung response và cách rẽ nhánh theo `errorCode`?
- [ ] Hiểu 4 sự kiện WS và quy tắc "kết nối lại thì gọi lại REST"?
- [ ] Mock có thiếu ca nào cần cho giao diện không?
- [ ] Máy đã có Node 18+ (Thịnh: Expo Go trên điện thoại; Tú: VS Code + Live Server)?
- [ ] Giờ họp tối có ổn với cả 3?
