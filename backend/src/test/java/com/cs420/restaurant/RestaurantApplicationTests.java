package com.cs420.restaurant;

import com.cs420.restaurant.common.TimeUtil;
import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.entity.OrderItem;
import com.cs420.restaurant.domain.enums.TableStatus;
import com.cs420.restaurant.dto.response.MenuItemResponse;
import com.cs420.restaurant.dto.response.TableResponse;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.MenuItemRepository;
import com.cs420.restaurant.repository.OrderRepository;
import com.cs420.restaurant.service.MenuItemService;
import com.cs420.restaurant.service.TableService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test tích hợp cần MySQL thật (docker compose up -d mysql), nên mặc định BỎ QUA
 * để `mvnw verify` chạy được trên máy không có DB.
 * Bật bằng biến môi trường DB_IT=true (kèm DB_PASSWORD hoặc application-local.yml).
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_IT", matches = "true")
class RestaurantApplicationTests {

    @Autowired
    private DiningTableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TableService tableService;

    @Autowired
    private MenuItemService menuItemService;

    @Test
    void contextLoadsAndSeedDataPresent() {
        assertThat(tableRepository.count()).isEqualTo(10);
        assertThat(menuItemRepository.count()).isEqualTo(30);

        MenuItem banhXeo = menuItemRepository.findById(9).orElseThrow();
        assertThat(banhXeo.getName()).isEqualTo("Bánh xèo");
        assertThat(banhXeo.getAvailable()).isFalse();
    }

    @Test
    void menuItemsSortedByCategoryThenId() {
        List<Integer> ids = menuItemService.listMenuItems().stream().map(MenuItemResponse::id).toList();
        assertThat(ids).containsExactly(1, 2, 3, 4, 5, 6, 16, 17, 18, 19, 20, 7, 8, 9, 10,
                21, 22, 23, 24, 25, 11, 12, 13, 14, 15, 26, 27, 28, 29, 30);
    }

    /** Chạy query tóm tắt order trên MySQL thật; @Transactional nên rollback, không để lại dữ liệu. */
    @Test
    @Transactional
    void tablesIncludeCurrentOrderFromRealQuery() {
        DiningTable table = tableRepository.findById(5).orElseThrow();
        table.setStatus(TableStatus.OCCUPIED);

        Order order = new Order();
        order.setTable(table);
        order.setWaiterName("Test");
        order.setNote("");
        order.setCreatedAt(TimeUtil.now());
        order.addItem(item(menuItemRepository.findById(1).orElseThrow(), 2));
        order.addItem(item(menuItemRepository.findById(11).orElseThrow(), 1));
        order.setTotal(55000L * 2 + 15000L);
        orderRepository.saveAndFlush(order);
        order.setOrderCode(String.format("OD-%04d", order.getId()));
        orderRepository.flush();

        List<TableResponse> tables = tableService.listTables();

        assertThat(tables).extracting(TableResponse::code)
                .containsExactly("B01", "B02", "B03", "B04", "B05", "B06", "B07", "B08", "B09", "B10");
        TableResponse b05 = tables.get(4);
        assertThat(b05.status()).isEqualTo(TableStatus.OCCUPIED);
        assertThat(b05.currentOrder()).isNotNull();
        assertThat(b05.currentOrder().id()).isEqualTo(order.getId());
        assertThat(b05.currentOrder().itemCount()).isEqualTo(3);
        assertThat(b05.currentOrder().total()).isEqualTo(125000L);
        assertThat(tables.get(0).currentOrder()).isNull();
    }

    private static OrderItem item(MenuItem menuItem, int quantity) {
        OrderItem it = new OrderItem();
        it.setMenuItem(menuItem);
        it.setItemName(menuItem.getName());
        it.setUnitPrice(menuItem.getPrice());
        it.setQuantity(quantity);
        it.setNote("");
        it.setCreatedAt(TimeUtil.now());
        return it;
    }
}
