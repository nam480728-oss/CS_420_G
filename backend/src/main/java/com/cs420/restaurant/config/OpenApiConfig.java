package com.cs420.restaurant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Thông tin hiển thị trên Swagger UI (/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantOpenApi() {
        return new OpenAPI().info(new Info()
                .title("CS_420 Restaurant API")
                .version("v1")
                .description("RESTful Web Service (JSON) cho hệ thống gọi món nhà hàng phân tán. "
                        + "Mọi response dùng khung {success, message, errorCode, data}. "
                        + "Sự kiện realtime qua WebSocket STOMP tại /ws (topic /topic/orders, /topic/tables)."));
    }
}
