package com.cs420.restaurant;

import com.cs420.restaurant.common.TimeUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class RestaurantApplication {

    public static void main(String[] args) {
        // JVM dùng giờ Việt Nam để mọi LocalDateTime.now() thống nhất với DB và client
        TimeZone.setDefault(TimeZone.getTimeZone(TimeUtil.ZONE));
        SpringApplication.run(RestaurantApplication.class, args);
    }
}
