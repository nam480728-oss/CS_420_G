package com.cs420.restaurant.controller;

import com.cs420.restaurant.common.ApiResponse;
import com.cs420.restaurant.dto.response.TableResponse;
import com.cs420.restaurant.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Tables", description = "Sơ đồ bàn")
@RestController
@RequestMapping("/api/v1/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @Operation(summary = "Danh sách bàn",
            description = "10 bàn sắp theo code. Bàn OCCUPIED có currentOrder (id, orderCode, itemCount = tổng "
                    + "quantity, total, createdAt) là order OPEN của bàn; bàn AVAILABLE có currentOrder = null.")
    @GetMapping
    public ApiResponse<List<TableResponse>> listTables() {
        return ApiResponse.ok(tableService.listTables());
    }
}
