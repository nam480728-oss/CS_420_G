package com.cs420.restaurant.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Mã lỗi theo hợp đồng API (docs/API.md mục 3), mỗi mã gắn với một HTTP status. */
@Getter
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy dữ liệu"),
    TABLE_OCCUPIED(HttpStatus.CONFLICT, "Bàn đang có khách"),
    MENU_ITEM_UNAVAILABLE(HttpStatus.BAD_REQUEST, "Món đã hết"),
    ORDER_NOT_OPEN(HttpStatus.CONFLICT, "Order đã đóng"),
    ORDER_ALREADY_PAID(HttpStatus.CONFLICT, "Order đã được thanh toán"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống, vui lòng thử lại");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }
}
