package com.cs420.restaurant.support;

import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.entity.OrderItem;
import com.cs420.restaurant.domain.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Dựng entity Order đúng kịch bản docs/mock (OD-0007 Bàn 05, OD-0008 Bàn 08). */
public final class SampleOrders {

    private static final Map<Integer, MenuItem> MENU = SeedData.menuItems().stream()
            .collect(Collectors.toMap(MenuItem::getId, Function.identity()));
    private static final Map<Integer, DiningTable> TABLES = SeedData.tables(Set.of(5, 8)).stream()
            .collect(Collectors.toMap(DiningTable::getId, Function.identity()));

    private SampleOrders() {
    }

    public static MenuItem menu(int id) {
        return MENU.get(id);
    }

    public static DiningTable table(int id) {
        return TABLES.get(id);
    }

    /** OD-0007, Bàn 05, Thịnh: Phở bò tái ×2 "ít hành" + Trà chanh ×1 = 125000. */
    public static Order od0007() {
        LocalDateTime at = LocalDateTime.of(2026, 12, 2, 11, 2, 10);
        return order(7, 5, "Thịnh", at, List.of(
                item(13, 1, 2, "ít hành", at),
                item(14, 11, 1, "", at)));
    }

    /** OD-0008, Bàn 08, Nhân viên 4: Cơm tấm ×1 + Cà phê sữa đá ×2 = 95000. */
    public static Order od0008() {
        LocalDateTime at = LocalDateTime.of(2026, 12, 2, 11, 15, 40);
        return order(8, 8, "Nhân viên 4", at, List.of(
                item(15, 3, 1, "", at),
                item(16, 12, 2, "", at)));
    }

    public static Order order(int id, int tableId, String waiter, LocalDateTime at, List<OrderItem> items) {
        Order o = new Order();
        o.setId(id);
        o.setOrderCode(String.format("OD-%04d", id));
        o.setTable(table(tableId));
        o.setWaiterName(waiter);
        o.setNote("");
        o.setStatus(OrderStatus.OPEN);
        o.setCreatedAt(at);
        items.forEach(o::addItem);
        o.setTotal(items.stream().mapToLong(OrderItem::getLineTotal).sum());
        return o;
    }

    public static OrderItem item(int id, int menuId, int qty, String note, LocalDateTime at) {
        MenuItem m = menu(menuId);
        OrderItem it = new OrderItem();
        it.setId(id);
        it.setMenuItem(m);
        it.setItemName(m.getName());
        it.setUnitPrice(m.getPrice());
        it.setQuantity(qty);
        it.setNote(note);
        it.setCreatedAt(at);
        return it;
    }
}
