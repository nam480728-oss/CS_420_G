package com.cs420.restaurant.realtime;

/**
 * Spring ApplicationEvent nội bộ: order vừa đổi (tạo / thêm món / thanh toán).
 * Listener sẽ nạp lại Order đầy đủ theo orderId SAU KHI COMMIT rồi đẩy lên /topic/orders.
 * orderCode, tableName chỉ để ghi log.
 */
public record OrderChangedEvent(EventType type, Integer orderId, String orderCode, String tableName) {
}
