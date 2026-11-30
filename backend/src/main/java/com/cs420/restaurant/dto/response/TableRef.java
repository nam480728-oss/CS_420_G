package com.cs420.restaurant.dto.response;

/** Thông tin bàn rút gọn nằm trong Order: {id, code, name}. */
public record TableRef(Integer id, String code, String name) {
}
