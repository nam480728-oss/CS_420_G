package com.cs420.restaurant.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Một món trong request gọi món. */
public record OrderItemRequest(
        @NotNull(message = "là bắt buộc")
        Integer menuItemId,

        @NotNull(message = "là bắt buộc")
        @Min(value = 1, message = "phải từ 1 đến 50")
        @Max(value = 50, message = "phải từ 1 đến 50")
        Integer quantity,

        @Size(max = 255, message = "tối đa 255 ký tự")
        String note) {
}
