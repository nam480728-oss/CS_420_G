package com.cs420.restaurant.mapper;

import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.dto.response.CurrentOrderSummary;
import com.cs420.restaurant.dto.response.TableResponse;
import com.cs420.restaurant.repository.projection.OpenOrderSummaryRow;

/** Map thủ công DiningTable → TableResponse. */
public final class TableMapper {

    private TableMapper() {
    }

    public static TableResponse toResponse(DiningTable table, OpenOrderSummaryRow openOrder) {
        return new TableResponse(table.getId(), table.getCode(), table.getName(), table.getArea(),
                table.getCapacity(), table.getStatus(), toSummary(openOrder));
    }

    public static CurrentOrderSummary toSummary(OpenOrderSummaryRow row) {
        if (row == null) {
            return null;
        }
        return new CurrentOrderSummary(row.orderId(), row.orderCode(),
                row.itemCount() == null ? 0 : row.itemCount().intValue(),
                row.total() == null ? 0L : row.total(),
                row.createdAt());
    }
}
