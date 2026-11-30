package com.cs420.restaurant.dto.response;

import com.cs420.restaurant.domain.enums.TableStatus;

/** Một bàn trong GET /tables. currentOrder luôn có mặt (null khi bàn trống). */
public record TableResponse(Integer id, String code, String name, String area, Integer capacity,
                            TableStatus status, CurrentOrderSummary currentOrder) {
}
