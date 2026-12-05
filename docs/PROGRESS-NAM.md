# Tiến độ task của Nam (Back-end)

Cập nhật lần cuối: 06/12/2026 (đã tích hợp App của Thịnh và Web của Tú với Back-end). Trello: tự tích subtask/card khi xong (theo yêu cầu của Nam).

| Mã task | Tên | Hạn | Trạng thái | Nhánh/PR | Ghi chú |
|---|---|---|---|---|---|
| COM-01 | Dựng khung repo | T2 30/11 | Đã duyệt | `main` (b01659f), `develop` | README, .gitignore, .gitattributes, .editorconfig, README giữ chỗ, PR template. `plan_Nam.md` đã gỡ khỏi repo (.gitignore) |
| BE-02 | API Contract + mock JSON | T2 30/11 | Đã duyệt | `develop` (ab68c65) | `docs/API.md`, `CONVENTIONS.md`, `CHANGELOG-API.md`, 8 file mock đã kiểm tra bằng script |
| COM-00 | Kickoff cho nhóm | T2 30/11 | Đã duyệt | `develop` (903dc7d) | `docs/KICKOFF.md`: tin nhắn, checklist, nội dung họp |
| BE-01 | Khởi tạo Spring Boot + MySQL + dữ liệu mẫu | T2 30/11 | Đã duyệt | merge vào `develop` (eb479f1) | Spring Boot 3.5.16, Java 17. MySQL Docker ở cổng 3307 (XAMPP giữ 3306), auth `mysql_native_password` cho Navicat |
| BE-03 | API bàn + menu + Swagger + Postman | T3 01/12 | Đã duyệt | merge vào `develop` (d880a23) | `GET /tables` (2 query, không N+1), `GET /menu-items`; JSON khớp 100% mock |
| BE-04 ⭐ | API Order | T4 02/12 | Đã duyệt | merge vào `develop` (e16276a) | 4 endpoint order, khóa dòng bàn/order, sự kiện sau commit |
| BE-05 ⭐ | WebSocket STOMP realtime | T4 02/12 | Đã duyệt | merge vào `develop` (5ef900b) | `/ws` + 2 topic, phát sau commit, `docs/ws-test.html`; 56/56 test; độ trễ REST→client ~142 ms; tự kết nối lại sau khi tắt/bật server |
| BE-06 | Thanh toán + ORDER_PAID | T5 03/12 | Đã duyệt | merge vào `develop` (ac84b43) | `POST /orders/{id}/pay`, khóa order + bàn, ORDER_PAID + TABLE_STATUS_CHANGED; 62/62 test; Postman 57/57 + folder "Luồng demo" |
| BE-07 | Docker Compose + test LAN 3 thiết bị | T6 04/12 | Đã duyệt (chờ test LAN) | merge vào `develop` (d58c344) | Dockerfile + compose backend, `docs/LAN-TEST.md`; up từ đầu 19 s, stop/start giữ dữ liệu. **Còn:** test 3 thiết bị cùng Thịnh & Tú, rồi merge `main` + tag `v1.0` |
| COM-03 | Sơ đồ kiến trúc + báo cáo Back-end | T7 05/12 | Đã duyệt (phần Nam) | merge vào `develop` (1153f9a) | 7 sơ đồ Mermaid + PNG, `docs/report/backend.md`, dàn ý `docs/report/README.md`. Còn: Thịnh/Tú viết `app.md`, `web.md`; gộp bản cuối |
| COM-04/05 | Slide + kịch bản demo | T7 05/12 – CN 06/12 | Đã duyệt (phần tài liệu) | merge vào `develop` | `docs/DEMO.md` (chuẩn bị, B0–B5 có lời nói, dự phòng, 12 câu hỏi đáp), `docs/report/slides-backend.md` (slide 3–5). Còn: chạy thử 2 lần, demo |
| WEB-06 | Tích hợp Web của Tú với Back-end | T6 04/12 | Đã duyệt | `feature/WEB-06-integrate` (từ `tu-web`), merge vào `develop` | Nam cho phép sửa `web/`. Sửa tên field theo hợp đồng, tải lại dữ liệu mỗi lần kết nối, nút Thanh toán luôn thấy được, `?server=IP`. Back-end phục vụ luôn trang Web tại `http://<IP-LAN>:8080/`. 65/65 test Java, 24/24 kiểm tra trên Chrome với backend thật |
| APP-INT | Tích hợp App của Thịnh với Back-end | CN 06/12 | Chờ duyệt | `feature/APP-integrate` (gộp `feature/APP-06-mock-server` + `feature/COM-03-report-app`) | Không sửa `mobile/`. Expo Doctor 20/20, đóng gói Android + web OK. 24/24 kiểm tra App + Web + Back-end thật trên Chrome (order hiện trên Web ~0,24 s, thêm món, 409, thanh toán, tắt/bật server). Cập nhật README, DEMO.md (Expo Go, màn Server ⚙), `run.bat` in hướng dẫn App |
| BE-03 (bổ sung) | Thêm 15 món cho demo | T7 05/12 | Đã duyệt | `feature/BE-03-demo-menu` | Menu 30 món (id 16–30 mới), đồng bộ `data.sql`, mock, API.md, CHANGELOG v1.0.1, Postman, test 65/65; kèm `run.bat` in link |

**Trạng thái:** Chưa làm / Đang làm / Chờ duyệt / Đã duyệt.

## Môi trường máy Nam (đã cài ngày 30/11)
- JDK: Temurin 17.0.21 (`C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot`)
- Docker Desktop 4.100.1 (engine 29.9.3) + WSL 2
- MySQL Docker: `localhost:3307` (Navicat: kết nối "CS420 Docker", root / root123)
- IP LAN: `192.168.1.48` (sáng 30/11) → `10.168.173.89` (trưa 30/11, mạng **Public**). Đổi mạng là đổi IP, phải báo Thịnh/Tú

## Đang chờ người khác (cập nhật 06/12/2026)
- App (Thịnh) và Web (Tú) đã có code; App chạy qua LAN bằng Expo Go (nhóm thống nhất không build APK). Chưa test trên điện thoại thật.
- **BE-07 ST4–ST5:** test 3 thiết bị qua LAN, rồi merge `develop` → `main` + tag `v1.0`. Cần có App.
- **COM-03:** đã có `docs/report/app.md` (Thịnh); chờ `docs/report/web.md` (Tú) để gộp bản cuối.
- **COM-05:** chạy thử 2 lần + demo (CN 06/12). Cần có App và Web.
