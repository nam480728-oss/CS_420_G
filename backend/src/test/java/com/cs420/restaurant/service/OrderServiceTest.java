package com.cs420.restaurant.service;

import com.cs420.restaurant.common.BusinessException;
import com.cs420.restaurant.common.ErrorCode;
import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.entity.OrderItem;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.domain.enums.PaymentMethod;
import com.cs420.restaurant.domain.enums.TableStatus;
import com.cs420.restaurant.dto.request.AddItemsRequest;
import com.cs420.restaurant.dto.request.CreateOrderRequest;
import com.cs420.restaurant.dto.request.OrderItemRequest;
import com.cs420.restaurant.dto.request.PayOrderRequest;
import com.cs420.restaurant.dto.response.OrderResponse;
import com.cs420.restaurant.realtime.EventType;
import com.cs420.restaurant.realtime.OrderChangedEvent;
import com.cs420.restaurant.realtime.TableStatusChangedEvent;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.MenuItemRepository;
import com.cs420.restaurant.repository.OrderRepository;
import com.cs420.restaurant.support.SampleOrders;
import com.cs420.restaurant.support.SeedData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock
    private DiningTableRepository tableRepository;
    @Mock
    private MenuItemRepository menuItemRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ApplicationEventPublisher events;

    @InjectMocks
    private OrderService orderService;

    /** Giả lập IDENTITY của MySQL: gán id cho order và các dòng món khi save/flush. */
    private final AtomicInteger itemIdSeq = new AtomicInteger(17);

    @BeforeEach
    void setUp() {
        when(menuItemRepository.findAllById(anyCollection())).thenAnswer(inv -> {
            Collection<Integer> ids = inv.getArgument(0);
            return SeedData.menuItems().stream().filter(m -> ids.contains(m.getId())).toList();
        });
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(9);
            assignItemIds(o);
            return o;
        });
    }

    private void assignItemIds(Order o) {
        for (OrderItem it : o.getItems()) {
            if (it.getId() == null) {
                it.setId(itemIdSeq.getAndIncrement());
            }
        }
    }

    private DiningTable availableTable(int id) {
        DiningTable t = SeedData.tables(Set.of()).get(id - 1);
        when(tableRepository.findByIdForUpdate(id)).thenReturn(Optional.of(t));
        return t;
    }

    private static CreateOrderRequest createReq(int tableId, OrderItemRequest... items) {
        return new CreateOrderRequest(tableId, "Thịnh", null, List.of(items));
    }

    // ---------- createOrder ----------

    @Test
    void createOrderSuccess() {
        DiningTable b03 = availableTable(3);

        OrderResponse res = orderService.createOrder(createReq(3,
                new OrderItemRequest(2, 1, null),       // Bún bò Huế 50000
                new OrderItemRequest(13, 1, "")));      // Nước cam ép 30000

        assertThat(res.id()).isEqualTo(9);
        assertThat(res.orderCode()).isEqualTo("OD-0009");
        assertThat(res.status()).isEqualTo(OrderStatus.OPEN);
        assertThat(res.table().name()).isEqualTo("Bàn 03");
        assertThat(res.waiterName()).isEqualTo("Thịnh");
        assertThat(res.note()).isEqualTo("");                // null → ""
        assertThat(res.items()).extracting("id").containsExactly(17, 18);
        assertThat(res.items()).extracting("itemName").containsExactly("Bún bò Huế", "Nước cam ép");
        assertThat(res.items().get(0).note()).isEqualTo("");
        assertThat(res.itemCount()).isEqualTo(2);
        assertThat(res.total()).isEqualTo(80000L);
        assertThat(res.paymentMethod()).isNull();
        assertThat(res.paidAt()).isNull();
        assertThat(res.createdAt()).isEqualTo(res.items().get(0).createdAt());
        assertThat(b03.getStatus()).isEqualTo(TableStatus.OCCUPIED);
    }

    @Test
    void createOrderPublishesCreatedAndTableEvents() {
        availableTable(3);

        orderService.createOrder(createReq(3, new OrderItemRequest(2, 1, null)));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(events, times(2)).publishEvent(captor.capture());
        assertThat(captor.getAllValues().get(0))
                .isEqualTo(new OrderChangedEvent(EventType.ORDER_CREATED, 9, "OD-0009", "Bàn 03"));
        assertThat(captor.getAllValues().get(1))
                .isEqualTo(new TableStatusChangedEvent(3, "Bàn 03", TableStatus.OCCUPIED));
    }

    @Test
    void createOrderTotalIsSumOfUnitPriceTimesQuantity() {
        availableTable(1);

        OrderResponse res = orderService.createOrder(createReq(1,
                new OrderItemRequest(1, 2, "ít hành"),  // 55000 × 2 = 110000
                new OrderItemRequest(11, 3, null),      // 15000 × 3 =  45000
                new OrderItemRequest(1, 1, null)));     // 55000 × 1 =  55000 (cùng món → dòng riêng)

        assertThat(res.items()).hasSize(3);
        assertThat(res.items()).extracting("lineTotal").containsExactly(110000L, 45000L, 55000L);
        assertThat(res.total()).isEqualTo(210000L);
        assertThat(res.itemCount()).isEqualTo(6);
    }

    @Test
    void createOrderOnOccupiedTableThrowsTableOccupied() {
        DiningTable b05 = SeedData.tables(Set.of(5)).get(4);
        when(tableRepository.findByIdForUpdate(5)).thenReturn(Optional.of(b05));

        assertThatThrownBy(() -> orderService.createOrder(createReq(5, new OrderItemRequest(1, 1, null))))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Bàn 05 đang có khách")
                .extracting("errorCode").isEqualTo(ErrorCode.TABLE_OCCUPIED);
        verify(orderRepository, never()).saveAndFlush(any());
        verify(events, never()).publishEvent(any());
    }

    @Test
    void createOrderWithUnavailableItemThrowsMenuItemUnavailable() {
        DiningTable b03 = availableTable(3);

        assertThatThrownBy(() -> orderService.createOrder(createReq(3,
                new OrderItemRequest(1, 1, null),
                new OrderItemRequest(9, 1, null))))     // Bánh xèo – hết
                .isInstanceOf(BusinessException.class)
                .hasMessage("Món Bánh xèo đã hết")
                .extracting("errorCode").isEqualTo(ErrorCode.MENU_ITEM_UNAVAILABLE);
        assertThat(b03.getStatus()).isEqualTo(TableStatus.AVAILABLE);
        verify(orderRepository, never()).saveAndFlush(any());
    }

    @Test
    void createOrderUnknownTableThrowsNotFound() {
        when(tableRepository.findByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(createReq(99, new OrderItemRequest(1, 1, null))))
                .hasMessage("Không tìm thấy bàn 99")
                .extracting("errorCode").isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void createOrderUnknownMenuItemThrowsNotFound() {
        availableTable(3);

        assertThatThrownBy(() -> orderService.createOrder(createReq(3, new OrderItemRequest(999, 1, null))))
                .hasMessage("Không tìm thấy món 999")
                .extracting("errorCode").isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void tableCheckedBeforeMenuItems() {
        // Bàn có khách VÀ món hết → phải báo TABLE_OCCUPIED (thứ tự kiểm tra theo hợp đồng)
        when(tableRepository.findByIdForUpdate(5)).thenReturn(Optional.of(SeedData.tables(Set.of(5)).get(4)));

        assertThatThrownBy(() -> orderService.createOrder(createReq(5, new OrderItemRequest(9, 1, null))))
                .extracting("errorCode").isEqualTo(ErrorCode.TABLE_OCCUPIED);
    }

    // ---------- addItems ----------

    @Test
    void addItemsCreatesNewLinesAndUpdatesTotal() {
        Order od7 = SampleOrders.od0007();                         // 125000, itemCount 3
        when(orderRepository.findByIdForUpdate(7)).thenReturn(Optional.of(od7));
        when(orderRepository.saveAndFlush(any())).thenReturn(od7);
        org.mockito.Mockito.doAnswer(inv -> {
            assignItemIds(od7);
            return null;
        }).when(orderRepository).flush();

        OrderResponse res = orderService.addItems(7, new AddItemsRequest(List.of(
                new OrderItemRequest(1, 1, null))));                // thêm 1 Phở bò tái 55000

        assertThat(res.items()).hasSize(3);                         // dòng mới, không gộp vào dòng 13
        assertThat(res.items().get(0).quantity()).isEqualTo(2);
        assertThat(res.items().get(2).itemName()).isEqualTo("Phở bò tái");
        assertThat(res.items().get(2).quantity()).isEqualTo(1);
        assertThat(res.total()).isEqualTo(180000L);
        assertThat(res.itemCount()).isEqualTo(4);
        verify(events).publishEvent(new OrderChangedEvent(EventType.ORDER_ITEMS_ADDED, 7, "OD-0007", "Bàn 05"));
    }

    @Test
    void addItemsToPaidOrderThrowsOrderNotOpen() {
        Order od7 = SampleOrders.od0007();
        od7.setStatus(OrderStatus.PAID);
        od7.setPaymentMethod(PaymentMethod.CASH);
        od7.setPaidAt(LocalDateTime.of(2026, 12, 2, 11, 45));
        when(orderRepository.findByIdForUpdate(7)).thenReturn(Optional.of(od7));

        assertThatThrownBy(() -> orderService.addItems(7, new AddItemsRequest(List.of(new OrderItemRequest(1, 1, null)))))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Order OD-0007 đã đóng")
                .extracting("errorCode").isEqualTo(ErrorCode.ORDER_NOT_OPEN);
        assertThat(od7.getItems()).hasSize(2);
        verify(events, never()).publishEvent(any());
    }

    @Test
    void addItemsUnknownOrderThrowsNotFound() {
        when(orderRepository.findByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.addItems(99, new AddItemsRequest(List.of(new OrderItemRequest(1, 1, null)))))
                .hasMessage("Không tìm thấy order 99")
                .extracting("errorCode").isEqualTo(ErrorCode.NOT_FOUND);
    }

    // ---------- payOrder ----------

    @Test
    void payOrderMarksPaidAndFreesTable() {
        Order od7 = SampleOrders.od0007();
        DiningTable b05 = od7.getTable();
        when(orderRepository.findByIdForUpdate(7)).thenReturn(Optional.of(od7));
        when(tableRepository.findByIdForUpdate(5)).thenReturn(Optional.of(b05));

        OrderResponse res = orderService.payOrder(7, new PayOrderRequest(PaymentMethod.TRANSFER));

        assertThat(res.status()).isEqualTo(OrderStatus.PAID);
        assertThat(res.paymentMethod()).isEqualTo(PaymentMethod.TRANSFER);
        assertThat(res.paidAt()).isNotNull();
        assertThat(res.paidAt().getNano()).isZero();             // không có mili-giây
        assertThat(res.total()).isEqualTo(125000L);               // tổng tiền giữ nguyên
        assertThat(b05.getStatus()).isEqualTo(TableStatus.AVAILABLE);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(events, times(2)).publishEvent(captor.capture());
        assertThat(captor.getAllValues()).containsExactly(
                new OrderChangedEvent(EventType.ORDER_PAID, 7, "OD-0007", "Bàn 05"),
                new TableStatusChangedEvent(5, "Bàn 05", TableStatus.AVAILABLE));
    }

    @Test
    void payingTwiceThrowsOrderAlreadyPaid() {
        Order od7 = SampleOrders.od0007();
        LocalDateTime firstPaidAt = LocalDateTime.of(2026, 12, 2, 11, 45);
        od7.setStatus(OrderStatus.PAID);
        od7.setPaymentMethod(PaymentMethod.CASH);
        od7.setPaidAt(firstPaidAt);
        when(orderRepository.findByIdForUpdate(7)).thenReturn(Optional.of(od7));

        assertThatThrownBy(() -> orderService.payOrder(7, new PayOrderRequest(PaymentMethod.TRANSFER)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Order OD-0007 đã được thanh toán")
                .extracting("errorCode").isEqualTo(ErrorCode.ORDER_ALREADY_PAID);
        assertThat(od7.getPaymentMethod()).isEqualTo(PaymentMethod.CASH);   // không bị ghi đè
        assertThat(od7.getPaidAt()).isEqualTo(firstPaidAt);
        verify(events, never()).publishEvent(any());
    }

    @Test
    void payUnknownOrderThrowsNotFound() {
        when(orderRepository.findByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.payOrder(99, new PayOrderRequest(PaymentMethod.CASH)))
                .hasMessage("Không tìm thấy order 99")
                .extracting("errorCode").isEqualTo(ErrorCode.NOT_FOUND);
    }

    // ---------- get / list ----------

    @Test
    void getOrderNotFound() {
        when(orderRepository.findDetailById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(99))
                .hasMessage("Không tìm thấy order 99")
                .extracting("errorCode").isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void listOrdersWithoutStatusReturnsAll() {
        when(orderRepository.findAllDetail()).thenReturn(List.of(SampleOrders.od0007(), SampleOrders.od0008()));

        assertThat(orderService.listOrders(null)).extracting("orderCode").containsExactly("OD-0007", "OD-0008");
        verify(orderRepository, never()).findDetailByStatus(any());
    }
}
