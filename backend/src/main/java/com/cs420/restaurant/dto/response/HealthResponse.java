package com.cs420.restaurant.dto.response;

import java.time.LocalDateTime;

/** data của GET /health. */
public record HealthResponse(String status, LocalDateTime serverTime) {
}
