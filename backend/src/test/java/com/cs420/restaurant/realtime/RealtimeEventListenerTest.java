package com.cs420.restaurant.realtime;

import com.cs420.restaurant.config.JacksonConfig;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.domain.enums.PaymentMethod;
import com.cs420.restaurant.domain.enums.TableStatus;
import com.cs420.restaurant.mapper.OrderMapper;
import com.cs420.restaurant.repository.OrderRepository;
import com.cs420.restaurant.support.SampleOrders;
import com.cs420.restaurant.support.SeedData;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RealtimeEventListenerTest {

    private SimpMessagingTemplate messaging;
    private OrderRepository orderRepository;
    private RealtimeEventListener listener;

    /** ObjectMapper giống hệt của ứng dụng (Spring Boot + JacksonConfig). */
    private final ObjectMapper appMapper = buildAppMapper();

    private static ObjectMapper buildAppMapper() {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        new JacksonConfig().localDateTimeFormat().customize(builder);
        return builder.build().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @BeforeEach
    void setUp() {
        messaging = mock(SimpMessagingTemplate.class);
        orderRepository = mock(OrderRepository.class);
        PlatformTransactionManager txManager = mock(PlatformTransactionManager.class);
        when(txManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        listener = new RealtimeEventListener(messaging, orderRepository, txManager);
    }

    @SuppressWarnings("unchecked")
    private RealtimeMessage<Object> captureSent(String topic) {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(messaging).convertAndSend(eq(topic), captor.capture());
        return (RealtimeMessage<Object>) captor.getValue();
    }

    @Test
    void orderEventReloadsOrderAndSendsToOrdersTopic() {
        when(orderRepository.findDetailById(7)).thenReturn(Optional.of(SampleOrders.od0007()));

        listener.onOrderChanged(new OrderChangedEvent(EventType.ORDER_ITEMS_ADDED, 7, "OD-0007", "Bàn 05"));

        RealtimeMessage<Object> msg = captureSent("/topic/orders");
        assertThat(msg.type()).isEqualTo(EventType.ORDER_ITEMS_ADDED);
        assertThat(msg.timestamp()).isNotNull();
        assertThat(msg.data()).isEqualTo(OrderMapper.toResponse(SampleOrders.od0007()));
    }

    @Test
    void tableEventSendsTableIdAndStatus() {
        listener.onTableStatusChanged(new TableStatusChangedEvent(3, "Bàn 03", TableStatus.OCCUPIED));

        RealtimeMessage<Object> msg = captureSent("/topic/tables");
        assertThat(msg.type()).isEqualTo(EventType.TABLE_STATUS_CHANGED);
        assertThat(msg.data()).isEqualTo(new TableStatusPayload(3, TableStatus.OCCUPIED));
    }

    @Test
    void missingOrderSendsNothing() {
        when(orderRepository.findDetailById(99)).thenReturn(Optional.empty());

        listener.onOrderChanged(new OrderChangedEvent(EventType.ORDER_CREATED, 99, "OD-0099", "Bàn 01"));

        verify(messaging, never()).convertAndSend(anyString(), any(Object.class));
    }

    @Test
    void sendFailureDoesNotPropagate() {
        when(orderRepository.findDetailById(7)).thenReturn(Optional.of(SampleOrders.od0007()));
        doThrow(new IllegalStateException("broker down")).when(messaging).convertAndSend(anyString(), any(Object.class));

        assertThatCode(() -> listener.onOrderChanged(
                new OrderChangedEvent(EventType.ORDER_CREATED, 7, "OD-0007", "Bàn 05"))).doesNotThrowAnyException();
        assertThatCode(() -> listener.onTableStatusChanged(
                new TableStatusChangedEvent(5, "Bàn 05", TableStatus.OCCUPIED))).doesNotThrowAnyException();
    }

    // ---------- JSON khớp docs/mock/ws-*.json ----------

    @Test
    void orderCreatedJsonMatchesMockExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable());
        LocalDateTime at = LocalDateTime.of(2026, 12, 2, 11, 20, 5);
        Order od9 = SampleOrders.order(9, 3, "Thịnh", at, List.of(
                SampleOrders.item(17, 2, 1, "", at),      // Bún bò Huế
                SampleOrders.item(18, 13, 1, "", at)));   // Nước cam ép

        String json = appMapper.writeValueAsString(
                new RealtimeMessage<>(EventType.ORDER_CREATED, at, OrderMapper.toResponse(od9)));

        JSONAssert.assertEquals(SeedData.readMock("ws-order-created.json"), json, JSONCompareMode.STRICT);
    }

    @Test
    void orderPaidJsonMatchesMockExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable());
        LocalDateTime paidAt = LocalDateTime.of(2026, 12, 2, 11, 45, 0);   // giây = 0 vẫn phải in ":00"
        Order od7 = SampleOrders.od0007();
        od7.setStatus(OrderStatus.PAID);
        od7.setPaymentMethod(PaymentMethod.CASH);
        od7.setPaidAt(paidAt);

        String json = appMapper.writeValueAsString(
                new RealtimeMessage<>(EventType.ORDER_PAID, paidAt, OrderMapper.toResponse(od7)));

        JSONAssert.assertEquals(SeedData.readMock("ws-order-paid.json"), json, JSONCompareMode.STRICT);
    }

    @Test
    void tableStatusChangedJsonMatchesMockExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable());

        String json = appMapper.writeValueAsString(new RealtimeMessage<>(EventType.TABLE_STATUS_CHANGED,
                LocalDateTime.of(2026, 12, 2, 11, 20, 5), new TableStatusPayload(3, TableStatus.OCCUPIED)));

        JSONAssert.assertEquals(SeedData.readMock("ws-table-status-changed.json"), json, JSONCompareMode.STRICT);
    }
}
