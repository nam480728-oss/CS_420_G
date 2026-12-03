package com.cs420.restaurant.config;

import com.cs420.restaurant.common.TimeUtil;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cố định định dạng thời gian "2026-12-02T11:02:10": luôn có giây, không mili-giây, không múi giờ.
 * (Mặc định của Java sẽ bỏ phần giây khi giây = 0, ví dụ "2026-12-02T11:02".)
 */
@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(TimeUtil.DATE_TIME_PATTERN);

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateTimeFormat() {
        return builder -> builder
                .serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(FORMATTER))
                .deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer(FORMATTER));
    }
}
