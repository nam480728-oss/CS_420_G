package com.cs420.restaurant.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body của POST /orders/{id}/items. */
public record AddItemsRequest(
        @NotEmpty(message = "không được rỗng")
        @Size(max = 30, message = "tối đa 30 món")
        List<@NotNull(message = "không được null") @Valid OrderItemRequest> items) {
}
