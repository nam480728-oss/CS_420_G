package com.cs420.restaurant.realtime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Nhận sự kiện nghiệp vụ CHỈ SAU KHI transaction commit thành công
 * (transaction rollback thì không nhận gì).
 * BE-04: mới ghi log. BE-05: đẩy lên WebSocket STOMP.
 */
@Slf4j
@Component
public class RealtimeEventListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderChanged(OrderChangedEvent event) {
        log.info("[EVENT] {} {} ({}) – đã commit, sẽ phát lên /topic/orders ở BE-05",
                event.type(), event.orderCode(), event.tableName());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTableStatusChanged(TableStatusChangedEvent event) {
        log.info("[EVENT] {} {} → {} – đã commit, sẽ phát lên /topic/tables ở BE-05",
                EventType.TABLE_STATUS_CHANGED, event.tableName(), event.status());
    }
}
