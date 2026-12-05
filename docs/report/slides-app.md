# Slide 6 – Đồng bộ realtime và kết nối lại (Thịnh)

**Trên slide**
- Server đẩy sự kiện qua WebSocket STOMP **sau khi commit**; App chỉ nghe
- Bàn đổi trạng thái, App tự cập nhật, không cần làm mới
- Mất mạng: banner đỏ, thử lại mỗi 3 giây, nối lại thì tải lại qua REST

**Sơ đồ**
```
Web thu ngân ──POST /orders/{id}/pay──▶ Server ──commit──▶ MySQL
App ◀── ORDER_PAID, TABLE_STATUS_CHANGED ── Server
```

**Ảnh:** App lúc hiện banner mất kết nối, và sau khi kết nối lại.

**Lời nói (khoảng 40 giây)**
"Khi thu ngân thanh toán, server lưu vào cơ sở dữ liệu rồi mới phát sự kiện, nên App nhận được là dữ liệu chắc chắn đã lưu. Nếu mất kết nối, App có thể lỡ sự kiện, vì vậy mỗi lần kết nối lại App gọi lại REST để đồng bộ. Server luôn là nguồn dữ liệu đúng."
