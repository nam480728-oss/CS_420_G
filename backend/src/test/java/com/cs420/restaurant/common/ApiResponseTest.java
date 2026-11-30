package com.cs420.restaurant.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void okHasAllFourFieldsInOrder() throws Exception {
        String json = mapper.writeValueAsString(ApiResponse.ok(Map.of("status", "UP")));

        assertThat(json).isEqualTo("{\"success\":true,\"message\":\"OK\",\"errorCode\":null,\"data\":{\"status\":\"UP\"}}");
    }

    @Test
    void okWithMessage() throws Exception {
        JsonNode node = mapper.readTree(mapper.writeValueAsString(ApiResponse.ok("Đã mở order", List.of(1, 2))));

        assertThat(node.get("success").asBoolean()).isTrue();
        assertThat(node.get("message").asText()).isEqualTo("Đã mở order");
        assertThat(node.get("errorCode").isNull()).isTrue();
        assertThat(node.get("data").isArray()).isTrue();
    }

    @Test
    void errorKeepsNullDataField() throws Exception {
        String json = mapper.writeValueAsString(ApiResponse.error(ErrorCode.TABLE_OCCUPIED, "Bàn 05 đang có khách"));

        assertThat(json).isEqualTo(
                "{\"success\":false,\"message\":\"Bàn 05 đang có khách\",\"errorCode\":\"TABLE_OCCUPIED\",\"data\":null}");
    }

    @Test
    void errorCodesMapToContractHttpStatus() {
        assertThat(ErrorCode.VALIDATION_ERROR.getHttpStatus().value()).isEqualTo(400);
        assertThat(ErrorCode.NOT_FOUND.getHttpStatus().value()).isEqualTo(404);
        assertThat(ErrorCode.TABLE_OCCUPIED.getHttpStatus().value()).isEqualTo(409);
        assertThat(ErrorCode.MENU_ITEM_UNAVAILABLE.getHttpStatus().value()).isEqualTo(400);
        assertThat(ErrorCode.ORDER_NOT_OPEN.getHttpStatus().value()).isEqualTo(409);
        assertThat(ErrorCode.ORDER_ALREADY_PAID.getHttpStatus().value()).isEqualTo(409);
        assertThat(ErrorCode.INTERNAL_ERROR.getHttpStatus().value()).isEqualTo(500);
    }
}
