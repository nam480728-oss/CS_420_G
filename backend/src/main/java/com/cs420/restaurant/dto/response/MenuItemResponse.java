package com.cs420.restaurant.dto.response;

/** Một món trong GET /menu-items. imageUrl luôn có mặt (hiện là null). */
public record MenuItemResponse(Integer id, String name, String category, long price, String imageUrl,
                               boolean available) {
}
