# Tiến độ task của Nam (Back-end)

Cập nhật lần cuối: 30/11/2026 (sau GIAI ĐOẠN 0).

| Mã task | Tên | Hạn | Trạng thái | Nhánh/PR | Ghi chú |
|---|---|---|---|---|---|
| COM-01 | Dựng khung repo | T2 30/11 | Chờ duyệt | `main` (b01659f), `develop` | README, .gitignore, .gitattributes, .editorconfig, README giữ chỗ, PR template |
| BE-02 | API Contract + mock JSON | T2 30/11 | Chờ duyệt | `develop` (ab68c65) | `docs/API.md`, `CONVENTIONS.md`, `CHANGELOG-API.md`, 8 file mock đã kiểm tra bằng script |
| COM-00 | Kickoff cho nhóm | T2 30/11 | Chờ duyệt | `develop` (903dc7d) | `docs/KICKOFF.md`: tin nhắn, checklist, nội dung họp |
| BE-01 | Khởi tạo Spring Boot + MySQL + dữ liệu mẫu | T2 30/11 | Chờ duyệt | `feature/BE-01-init-backend` | Spring Boot 3.5.16, Java 17; 16/16 test qua; chưa merge |
| BE-03 | API bàn + menu + Swagger + Postman | T3 01/12 | Chưa làm | | |
| BE-04 ⭐ | API Order | T4 02/12 | Chưa làm | | Lõi demo |
| BE-05 ⭐ | WebSocket STOMP realtime | T4 02/12 | Chưa làm | | Lõi demo |
| BE-06 | Thanh toán + ORDER_PAID | T5 03/12 | Chưa làm | | |
| BE-07 | Docker Compose + test LAN 3 thiết bị | T6 04/12 | Chưa làm | | Code freeze 23:59; merge `main`, tag `v1.0` |
| COM-03 | Sơ đồ kiến trúc + báo cáo Back-end | T7 05/12 | Chưa làm | | |
| COM-04/05 | Slide + kịch bản demo | T7 05/12 – CN 06/12 | Chưa làm | | |

**Trạng thái:** Chưa làm / Đang làm / Chờ duyệt / Đã duyệt.

## Môi trường máy Nam (đã cài ngày 30/11)
- JDK: Temurin 17.0.21 (`C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot`)
- Docker Desktop 4.100.1 (engine 29.9.3) + WSL 2
- IP LAN lúc cài đặt: `192.168.1.48` (Wi-Fi, có thể đổi khi đổi mạng)
