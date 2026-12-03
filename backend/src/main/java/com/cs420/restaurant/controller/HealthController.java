package com.cs420.restaurant.controller;

import com.cs420.restaurant.common.ApiResponse;
import com.cs420.restaurant.common.TimeUtil;
import com.cs420.restaurant.dto.response.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health", description = "Kiểm tra server còn sống")
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @Operation(summary = "Kiểm tra server", description = "Trả status UP và giờ hiện tại của server (giờ VN).")
    @GetMapping
    public ApiResponse<HealthResponse> health() {
        return ApiResponse.ok(new HealthResponse("UP", TimeUtil.now()));
    }
}
