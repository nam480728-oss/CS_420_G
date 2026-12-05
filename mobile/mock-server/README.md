# Server giả (chỉ để test)

Làm theo `docs/API.md`: 8 API REST, WebSocket STOMP `/ws`, phục vụ luôn Web thu ngân ở `/`.
Dữ liệu nằm trong RAM, tắt là mất. **Không thay cho back-end Java của đồ án.**

```bash
cd mobile/mock-server
npm install
npm start          # cổng 8080, đổi bằng biến môi trường PORT
```

- Web: `http://localhost:8080/`
- App: bấm ⚙ ở Sơ đồ bàn, nhập IP máy đang chạy server (cùng Wi-Fi).
