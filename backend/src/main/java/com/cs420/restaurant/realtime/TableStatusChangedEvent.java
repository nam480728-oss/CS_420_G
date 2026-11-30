package com.cs420.restaurant.realtime;

import com.cs420.restaurant.domain.enums.TableStatus;

/** Spring ApplicationEvent nội bộ: bàn đổi trạng thái. Sẽ đẩy lên /topic/tables sau khi commit. */
public record TableStatusChangedEvent(Integer tableId, String tableName, TableStatus status) {
}
