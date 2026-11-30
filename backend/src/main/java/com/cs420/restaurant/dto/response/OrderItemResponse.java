package com.cs420.restaurant.dto.response;

import java.time.LocalDateTime;

/** Một dòng món trong Order. itemName và unitPrice là giá trị chụp lại lúc gọi. */
public record OrderItemResponse(Integer id, Integer menuItemId, String itemName, long unitPrice, int quantity,
                                long lineTotal, String note, LocalDateTime createdAt) {
}
