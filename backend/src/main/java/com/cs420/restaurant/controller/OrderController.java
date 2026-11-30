package com.cs420.restaurant.controller;

import com.cs420.restaurant.common.ApiResponse;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.dto.request.AddItemsRequest;
import com.cs420.restaurant.dto.request.CreateOrderRequest;
import com.cs420.restaurant.dto.request.PayOrderRequest;
import com.cs420.restaurant.dto.response.OrderResponse;
import com.cs420.restaurant.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Orders", description = "Gọi món, thêm món, xem order, thanh toán")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Mở order cho bàn trống (201)",
            description = "Lỗi: 400 VALIDATION_ERROR, 404 NOT_FOUND (bàn/món), 409 TABLE_OCCUPIED, "
                    + "400 MENU_ITEM_UNAVAILABLE. Thành công: phát ORDER_CREATED + TABLE_STATUS_CHANGED sau commit.")
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Đã mở order " + order.orderCode() + " cho " + order.table().name(), order));
    }

    @Operation(summary = "Thêm món vào order OPEN",
            description = "Mỗi lần thêm tạo dòng mới. Lỗi: 400, 404, 409 ORDER_NOT_OPEN, 400 MENU_ITEM_UNAVAILABLE. "
                    + "Thành công: phát ORDER_ITEMS_ADDED sau commit.")
    @PostMapping("/{id}/items")
    public ApiResponse<OrderResponse> addItems(@PathVariable Integer id,
                                               @Valid @RequestBody AddItemsRequest request) {
        OrderResponse order = orderService.addItems(id, request);
        return ApiResponse.ok("Đã thêm món vào order " + order.orderCode(), order);
    }

    @Operation(summary = "Thanh toán order, trả bàn",
            description = "Body {\"paymentMethod\": \"CASH\" | \"TRANSFER\"}. Lỗi: 400 VALIDATION_ERROR, 404 NOT_FOUND, "
                    + "409 ORDER_ALREADY_PAID. Thành công: phát ORDER_PAID + TABLE_STATUS_CHANGED(AVAILABLE) sau commit.")
    @PostMapping("/{id}/pay")
    public ApiResponse<OrderResponse> payOrder(@PathVariable Integer id, @Valid @RequestBody PayOrderRequest request) {
        OrderResponse order = orderService.payOrder(id, request);
        return ApiResponse.ok("Đã thanh toán order " + order.orderCode(), order);
    }

    @Operation(summary = "Chi tiết order", description = "Lỗi: 404 NOT_FOUND.")
    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getOrder(@PathVariable Integer id) {
        return ApiResponse.ok(orderService.getOrder(id));
    }

    @Operation(summary = "Danh sách order theo trạng thái",
            description = "status = OPEN | PAID, bỏ trống thì trả tất cả. Sắp theo createdAt tăng dần. "
                    + "Giá trị khác → 400 VALIDATION_ERROR.")
    @GetMapping
    public ApiResponse<List<OrderResponse>> listOrders(
            @Parameter(description = "OPEN hoặc PAID") @RequestParam(required = false) OrderStatus status) {
        return ApiResponse.ok(orderService.listOrders(status));
    }
}
