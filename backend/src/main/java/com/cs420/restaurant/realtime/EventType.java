package com.cs420.restaurant.realtime;

/** Loại sự kiện realtime (field "type" của message WebSocket). */
public enum EventType {
    ORDER_CREATED,
    ORDER_ITEMS_ADDED,
    ORDER_PAID,
    TABLE_STATUS_CHANGED
}
