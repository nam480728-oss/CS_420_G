package com.cs420.restaurant.controller;

import com.cs420.restaurant.common.ApiResponse;
import com.cs420.restaurant.dto.response.MenuItemResponse;
import com.cs420.restaurant.service.MenuItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Menu", description = "Thực đơn")
@RestController
@RequestMapping("/api/v1/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    @Operation(summary = "Danh sách món",
            description = "Sắp theo category (Món chính → Món phụ → Đồ uống) rồi theo id. "
                    + "available = false nghĩa là món đã hết, client làm mờ và không cho chọn.")
    @GetMapping
    public ApiResponse<List<MenuItemResponse>> listMenuItems() {
        return ApiResponse.ok(menuItemService.listMenuItems());
    }
}
