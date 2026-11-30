package com.cs420.restaurant.realtime;

import com.cs420.restaurant.domain.enums.TableStatus;

/** data của sự kiện TABLE_STATUS_CHANGED: {tableId, status}. */
public record TableStatusPayload(Integer tableId, TableStatus status) {
}
