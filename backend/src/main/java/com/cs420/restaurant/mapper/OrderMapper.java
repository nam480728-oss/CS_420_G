package com.cs420.restaurant.mapper;

import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.entity.OrderItem;
import com.cs420.restaurant.dto.response.OrderItemResponse;
import com.cs420.restaurant.dto.response.OrderResponse;
import com.cs420.restaurant.dto.response.TableRef;

import java.util.Comparator;
import java.util.List;

/** Map thủ công Order → OrderResponse. Phải gọi trong transaction (items, table là LAZY). */
public final class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .sorted(Comparator.comparing(OrderItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(OrderMapper::toItemResponse)
                .toList();
        int itemCount = items.stream().mapToInt(OrderItemResponse::quantity).sum();
        DiningTable t = order.getTable();

        return new OrderResponse(order.getId(), order.getOrderCode(), order.getStatus(),
                new TableRef(t.getId(), t.getCode(), t.getName()),
                order.getWaiterName(), nullToEmpty(order.getNote()), items, itemCount, order.getTotal(),
                order.getPaymentMethod(), order.getCreatedAt(), order.getPaidAt());
    }

    public static OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getId(), item.getMenuItem().getId(), item.getItemName(),
                item.getUnitPrice(), item.getQuantity(), item.getLineTotal(), nullToEmpty(item.getNote()),
                item.getCreatedAt());
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
