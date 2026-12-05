package com.cs420.restaurant.support;

import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.domain.enums.TableStatus;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Dữ liệu mẫu chuẩn (giống data.sql) dựng bằng entity, dùng cho test. */
public final class SeedData {

    /** Thư mục docs/mock tính từ thư mục backend/ (nơi Maven chạy test). */
    public static final Path MOCK_DIR = Path.of("..", "docs", "mock");

    private SeedData() {
    }

    public static List<DiningTable> tables(Set<Integer> occupiedIds) {
        Object[][] rows = {
                {1, "B01", "Bàn 01", "Tầng 1", 2}, {2, "B02", "Bàn 02", "Tầng 1", 2},
                {3, "B03", "Bàn 03", "Tầng 1", 4}, {4, "B04", "Bàn 04", "Tầng 1", 4},
                {5, "B05", "Bàn 05", "Tầng 1", 4}, {6, "B06", "Bàn 06", "Tầng 1", 6},
                {7, "B07", "Bàn 07", "Tầng 2", 4}, {8, "B08", "Bàn 08", "Tầng 2", 4},
                {9, "B09", "Bàn 09", "Tầng 2", 6}, {10, "B10", "Bàn 10", "Tầng 2", 8},
        };
        List<DiningTable> list = new ArrayList<>();
        for (Object[] r : rows) {
            DiningTable t = new DiningTable();
            t.setId((Integer) r[0]);
            t.setCode((String) r[1]);
            t.setName((String) r[2]);
            t.setArea((String) r[3]);
            t.setCapacity((Integer) r[4]);
            t.setStatus(occupiedIds.contains(t.getId()) ? TableStatus.OCCUPIED : TableStatus.AVAILABLE);
            list.add(t);
        }
        return list;
    }

    public static List<MenuItem> menuItems() {
        Object[][] rows = {
                {1, "Phở bò tái", "Món chính", 55000L, true}, {2, "Bún bò Huế", "Món chính", 50000L, true},
                {3, "Cơm tấm sườn bì chả", "Món chính", 45000L, true}, {4, "Bún chả Hà Nội", "Món chính", 45000L, true},
                {5, "Mì Quảng tôm thịt", "Món chính", 45000L, true}, {6, "Cơm gà xối mỡ", "Món chính", 50000L, true},
                {7, "Gỏi cuốn tôm thịt", "Món phụ", 30000L, true}, {8, "Chả giò", "Món phụ", 35000L, true},
                {9, "Bánh xèo", "Món phụ", 40000L, false}, {10, "Rau muống xào tỏi", "Món phụ", 30000L, true},
                {11, "Trà chanh", "Đồ uống", 15000L, true}, {12, "Cà phê sữa đá", "Đồ uống", 25000L, true},
                {13, "Nước cam ép", "Đồ uống", 30000L, true}, {14, "Trà đào cam sả", "Đồ uống", 35000L, true},
                {15, "Nước suối", "Đồ uống", 10000L, true},
                {16, "Bún riêu cua", "Món chính", 45000L, true},
                {17, "Hủ tiếu Nam Vang", "Món chính", 50000L, true},
                {18, "Bánh canh ghẹ", "Món chính", 60000L, true},
                {19, "Cơm chiên hải sản", "Món chính", 60000L, true},
                {20, "Bò lúc lắc khoai tây", "Món chính", 95000L, true},
                {21, "Nem nướng Nha Trang", "Món phụ", 45000L, true},
                {22, "Gỏi ngó sen tôm thịt", "Món phụ", 55000L, true},
                {23, "Đậu hũ chiên giòn", "Món phụ", 25000L, true},
                {24, "Khoai tây chiên", "Món phụ", 30000L, true},
                {25, "Canh chua cá lóc", "Món phụ", 55000L, true},
                {26, "Sinh tố bơ", "Đồ uống", 40000L, true},
                {27, "Nước dừa tươi", "Đồ uống", 30000L, true},
                {28, "Trà sữa trân châu", "Đồ uống", 35000L, true},
                {29, "Coca-Cola", "Đồ uống", 15000L, true},
                {30, "Trà đá", "Đồ uống", 5000L, true},
        };
        List<MenuItem> list = new ArrayList<>();
        for (Object[] r : rows) {
            MenuItem m = new MenuItem();
            m.setId((Integer) r[0]);
            m.setName((String) r[1]);
            m.setCategory((String) r[2]);
            m.setPrice((Long) r[3]);
            m.setImageUrl(null);
            m.setAvailable((Boolean) r[4]);
            list.add(m);
        }
        return list;
    }

    public static String readMock(String fileName) throws Exception {
        return Files.readString(MOCK_DIR.resolve(fileName));
    }

    public static boolean mockAvailable() {
        return Files.isDirectory(MOCK_DIR);
    }
}
