-- Dữ liệu mẫu chuẩn (khớp docs/API.md mục 9 và docs/mock/).
-- INSERT IGNORE + id cố định: khởi động lại không nhân đôi dữ liệu, không ghi đè trạng thái bàn,
-- không xóa order đã có. File này KHÔNG chứa order.

INSERT IGNORE INTO dining_tables (id, code, name, area, capacity, status) VALUES
  (1,  'B01', 'Bàn 01', 'Tầng 1', 2, 'AVAILABLE'),
  (2,  'B02', 'Bàn 02', 'Tầng 1', 2, 'AVAILABLE'),
  (3,  'B03', 'Bàn 03', 'Tầng 1', 4, 'AVAILABLE'),
  (4,  'B04', 'Bàn 04', 'Tầng 1', 4, 'AVAILABLE'),
  (5,  'B05', 'Bàn 05', 'Tầng 1', 4, 'AVAILABLE'),
  (6,  'B06', 'Bàn 06', 'Tầng 1', 6, 'AVAILABLE'),
  (7,  'B07', 'Bàn 07', 'Tầng 2', 4, 'AVAILABLE'),
  (8,  'B08', 'Bàn 08', 'Tầng 2', 4, 'AVAILABLE'),
  (9,  'B09', 'Bàn 09', 'Tầng 2', 6, 'AVAILABLE'),
  (10, 'B10', 'Bàn 10', 'Tầng 2', 8, 'AVAILABLE');

INSERT IGNORE INTO menu_items (id, name, category, price, image_url, available) VALUES
  (1,  'Phở bò tái',          'Món chính', 55000, NULL, TRUE),
  (2,  'Bún bò Huế',          'Món chính', 50000, NULL, TRUE),
  (3,  'Cơm tấm sườn bì chả', 'Món chính', 45000, NULL, TRUE),
  (4,  'Bún chả Hà Nội',      'Món chính', 45000, NULL, TRUE),
  (5,  'Mì Quảng tôm thịt',   'Món chính', 45000, NULL, TRUE),
  (6,  'Cơm gà xối mỡ',       'Món chính', 50000, NULL, TRUE),
  (7,  'Gỏi cuốn tôm thịt',   'Món phụ',   30000, NULL, TRUE),
  (8,  'Chả giò',             'Món phụ',   35000, NULL, TRUE),
  (9,  'Bánh xèo',            'Món phụ',   40000, NULL, FALSE),
  (10, 'Rau muống xào tỏi',   'Món phụ',   30000, NULL, TRUE),
  (11, 'Trà chanh',           'Đồ uống',   15000, NULL, TRUE),
  (12, 'Cà phê sữa đá',       'Đồ uống',   25000, NULL, TRUE),
  (13, 'Nước cam ép',         'Đồ uống',   30000, NULL, TRUE),
  (14, 'Trà đào cam sả',      'Đồ uống',   35000, NULL, TRUE),
  (15, 'Nước suối',           'Đồ uống',   10000, NULL, TRUE),
  -- Món thêm cho buổi demo (05/12/2026)
  (16, 'Bún riêu cua',        'Món chính', 45000, NULL, TRUE),
  (17, 'Hủ tiếu Nam Vang',    'Món chính', 50000, NULL, TRUE),
  (18, 'Bánh canh ghẹ',       'Món chính', 60000, NULL, TRUE),
  (19, 'Cơm chiên hải sản',   'Món chính', 60000, NULL, TRUE),
  (20, 'Bò lúc lắc khoai tây', 'Món chính', 95000, NULL, TRUE),
  (21, 'Nem nướng Nha Trang', 'Món phụ',   45000, NULL, TRUE),
  (22, 'Gỏi ngó sen tôm thịt', 'Món phụ',   55000, NULL, TRUE),
  (23, 'Đậu hũ chiên giòn',   'Món phụ',   25000, NULL, TRUE),
  (24, 'Khoai tây chiên',     'Món phụ',   30000, NULL, TRUE),
  (25, 'Canh chua cá lóc',    'Món phụ',   55000, NULL, TRUE),
  (26, 'Sinh tố bơ',          'Đồ uống',   40000, NULL, TRUE),
  (27, 'Nước dừa tươi',       'Đồ uống',   30000, NULL, TRUE),
  (28, 'Trà sữa trân châu',   'Đồ uống',   35000, NULL, TRUE),
  (29, 'Coca-Cola',           'Đồ uống',   15000, NULL, TRUE),
  (30, 'Trà đá',              'Đồ uống',    5000, NULL, TRUE);
