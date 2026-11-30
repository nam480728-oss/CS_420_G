package com.cs420.restaurant.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body của POST /orders. */
public record CreateOrderRequest(
        @NotNull(message = "là bắt buộc")
        Integer tableId,

        @NotBlank(message = "không được rỗng")
        @Size(max = 50, message = "tối đa 50 ký tự")
        String waiterName,

        @Size(max = 255, message = "tối đa 255 ký tự")
        String note,

        @NotEmpty(message = "không được rỗng")
        @Size(max = 30, message = "tối đa 30 món")
        List<@NotNull(message = "không được null") @Valid OrderItemRequest> items) {
}
