package com.cs420.restaurant.repository.projection;

import java.time.LocalDateTime;

/** Một dòng kết quả của query tóm tắt order (đã cộng sẵn quantity), tránh N+1 khi dựng GET /tables. */
public record OpenOrderSummaryRow(Integer tableId, Integer orderId, String orderCode, Long itemCount, Long total,
                                  LocalDateTime createdAt) {
}
