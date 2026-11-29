package com.cs420.restaurant;

import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.MenuItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test tích hợp cần MySQL thật (docker compose up -d mysql), nên mặc định BỎ QUA
 * để `mvnw verify` chạy được trên máy không có DB.
 * Bật bằng biến môi trường DB_IT=true (kèm DB_PASSWORD hoặc application-local.yml).
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_IT", matches = "true")
class RestaurantApplicationTests {

    @Autowired
    private DiningTableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Test
    void contextLoadsAndSeedDataPresent() {
        assertThat(tableRepository.count()).isEqualTo(10);
        assertThat(menuItemRepository.count()).isEqualTo(15);

        MenuItem banhXeo = menuItemRepository.findById(9).orElseThrow();
        assertThat(banhXeo.getName()).isEqualTo("Bánh xèo");
        assertThat(banhXeo.getAvailable()).isFalse();
    }
}
