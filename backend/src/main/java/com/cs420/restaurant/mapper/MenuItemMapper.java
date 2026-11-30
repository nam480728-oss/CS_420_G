package com.cs420.restaurant.mapper;

import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.dto.response.MenuItemResponse;

/** Map thủ công MenuItem → MenuItemResponse. */
public final class MenuItemMapper {

    private MenuItemMapper() {
    }

    public static MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(), item.getCategory(), item.getPrice(),
                item.getImageUrl(), Boolean.TRUE.equals(item.getAvailable()));
    }
}
