package com.cs420.restaurant.dto.response;

import java.time.LocalDateTime;

/** Tóm tắt order OPEN của một bàn, dùng trong GET /tables. itemCount = tổng quantity. */
public record CurrentOrderSummary(Integer id, String orderCode, int itemCount, long total, LocalDateTime createdAt) {
}
