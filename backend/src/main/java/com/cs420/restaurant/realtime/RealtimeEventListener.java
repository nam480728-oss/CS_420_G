package com.cs420.restaurant.realtime;

import com.cs420.restaurant.common.TimeUtil;
import com.cs420.restaurant.dto.response.OrderResponse;
import com.cs420.restaurant.mapper.OrderMapper;
import com.cs420.restaurant.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Đẩy sự kiện lên WebSocket CHỈ SAU KHI transaction commit thành công
 * (rollback thì không phát gì), nên client nhận được là dữ liệu đã nằm trong DB.
 */
@Slf4j
@Component
public class RealtimeEventListener {

    public static final String TOPIC_ORDERS = "/topic/orders";
    public static final String TOPIC_TABLES = "/topic/tables";

    private final SimpMessagingTemplate messaging;
    private final OrderRepository orderRepository;
    private final TransactionTemplate readOnlyTx;

    public RealtimeEventListener(SimpMessagingTemplate messaging, OrderRepository orderRepository,
                                 PlatformTransactionManager txManager) {
        this.messaging = messaging;
        this.orderRepository = orderRepository;
        // Transaction MỚI, chỉ đọc: transaction cũ đã commit xong, không dùng lại được
        this.readOnlyTx = new TransactionTemplate(txManager);
        this.readOnlyTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.readOnlyTx.setReadOnly(true);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderChanged(OrderChangedEvent event) {
        try {
            // Nạp lại Order đầy đủ từ DB (đúng dữ liệu đã commit)
            OrderResponse order = readOnlyTx.execute(status -> orderRepository.findDetailById(event.orderId())
                    .map(OrderMapper::toResponse)
                    .orElse(null));
            if (order == null) {
                log.warn("[WS] Bỏ qua {}: không tìm thấy order {}", event.type(), event.orderId());
                return;
            }
            messaging.convertAndSend(TOPIC_ORDERS, new RealtimeMessage<>(event.type(), TimeUtil.now(), order));
            log.info("[WS] {} {} {} ({})", TOPIC_ORDERS, event.type(), order.orderCode(), order.table().name());
        } catch (RuntimeException ex) {
            // Dữ liệu đã commit: lỗi phát WS không được làm hỏng response REST. Client sẽ đồng bộ lại bằng REST.
            log.error("[WS] Lỗi phát {} cho order {}", event.type(), event.orderId(), ex);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTableStatusChanged(TableStatusChangedEvent event) {
        try {
            messaging.convertAndSend(TOPIC_TABLES, new RealtimeMessage<>(EventType.TABLE_STATUS_CHANGED,
                    TimeUtil.now(), new TableStatusPayload(event.tableId(), event.status())));
            log.info("[WS] {} {} {} → {}", TOPIC_TABLES, EventType.TABLE_STATUS_CHANGED, event.tableName(),
                    event.status());
        } catch (RuntimeException ex) {
            log.error("[WS] Lỗi phát TABLE_STATUS_CHANGED cho bàn {}", event.tableId(), ex);
        }
    }
}
