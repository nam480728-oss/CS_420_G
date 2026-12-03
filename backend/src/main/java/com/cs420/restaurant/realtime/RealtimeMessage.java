package com.cs420.restaurant.realtime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;

/** Khung body của mọi message STOMP: {type, timestamp, data}. timestamp là lúc server phát. */
@JsonPropertyOrder({"type", "timestamp", "data"})
public record RealtimeMessage<T>(EventType type, LocalDateTime timestamp, T data) {
}
