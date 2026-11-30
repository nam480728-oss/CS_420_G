package com.cs420.restaurant.dto.response;

import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.domain.enums.PaymentMethod;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Object Order dùng chung cho mọi API order và cho data của sự kiện WebSocket.
 * paymentMethod, paidAt luôn có mặt (null khi chưa thanh toán).
 */
public record OrderResponse(Integer id, String orderCode, OrderStatus status, TableRef table, String waiterName,
                            String note, List<OrderItemResponse> items, int itemCount, long total,
                            PaymentMethod paymentMethod, LocalDateTime createdAt, LocalDateTime paidAt) {
}
