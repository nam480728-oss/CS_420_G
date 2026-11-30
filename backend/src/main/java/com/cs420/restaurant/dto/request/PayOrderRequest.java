package com.cs420.restaurant.dto.request;

import com.cs420.restaurant.domain.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

/** Body của POST /orders/{id}/pay. Giá trị khác CASH/TRANSFER → 400 (GlobalExceptionHandler). */
public record PayOrderRequest(
        @NotNull(message = "là bắt buộc")
        PaymentMethod paymentMethod) {
}
