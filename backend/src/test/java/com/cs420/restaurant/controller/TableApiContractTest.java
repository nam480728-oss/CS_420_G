package com.cs420.restaurant.controller;

import com.cs420.restaurant.config.JacksonConfig;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.OrderRepository;
import com.cs420.restaurant.repository.projection.OpenOrderSummaryRow;
import com.cs420.restaurant.service.TableService;
import com.cs420.restaurant.support.SeedData;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test hợp đồng: dựng đúng kịch bản mock (Bàn 05 – OD-0007, Bàn 08 – OD-0008),
 * gọi GET /api/v1/tables và so JSON trả về với docs/mock/tables.json ở chế độ STRICT
 * (đủ field, kể cả field null, đúng thứ tự phần tử).
 */
@WebMvcTest(TableController.class)
@Import({TableService.class, JacksonConfig.class})
class TableApiContractTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DiningTableRepository tableRepository;

    @MockitoBean
    private OrderRepository orderRepository;

    @Test
    void getTablesMatchesMockFileExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable(), "Không có docs/mock (ví dụ khi build trong Docker)");

        when(tableRepository.findAllByOrderByCodeAsc()).thenReturn(SeedData.tables(Set.of(5, 8)));
        when(orderRepository.summarizeByStatus(OrderStatus.OPEN)).thenReturn(List.of(
                new OpenOrderSummaryRow(5, 7, "OD-0007", 3L, 125000L, LocalDateTime.of(2026, 12, 2, 11, 2, 10)),
                new OpenOrderSummaryRow(8, 8, "OD-0008", 3L, 95000L, LocalDateTime.of(2026, 12, 2, 11, 15, 40))));

        String body = mvc.perform(get("/api/v1/tables"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JSONAssert.assertEquals(SeedData.readMock("tables.json"), body, JSONCompareMode.STRICT);
        // Đúng 1 query lấy order OPEN cho cả 10 bàn (không N+1)
        verify(orderRepository, times(1)).summarizeByStatus(OrderStatus.OPEN);
    }

    @Test
    void allTablesAvailableWhenNoOpenOrder() throws Exception {
        when(tableRepository.findAllByOrderByCodeAsc()).thenReturn(SeedData.tables(Set.of()));
        when(orderRepository.summarizeByStatus(OrderStatus.OPEN)).thenReturn(List.of());

        mvc.perform(get("/api/v1/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(10))
                .andExpect(jsonPath("$.data[*].status", everyItem(is("AVAILABLE"))))
                .andExpect(jsonPath("$.data[0].currentOrder").value(nullValue()))
                // currentOrder phải CÓ MẶT với giá trị null (jsonPath coi null là "không tồn tại" nên kiểm chuỗi)
                .andExpect(content().string(containsString("\"status\":\"AVAILABLE\",\"currentOrder\":null")));
    }
}
