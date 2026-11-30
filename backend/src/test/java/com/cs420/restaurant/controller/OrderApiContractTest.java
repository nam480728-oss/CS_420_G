package com.cs420.restaurant.controller;

import com.cs420.restaurant.config.JacksonConfig;
import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.MenuItemRepository;
import com.cs420.restaurant.repository.OrderRepository;
import com.cs420.restaurant.service.OrderService;
import com.cs420.restaurant.support.SampleOrders;
import com.cs420.restaurant.support.SeedData;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test API order qua HTTP: JSON khớp STRICT với docs/mock/order.json, orders-open.json
 * và validation trả đúng mã lỗi + message tiếng Việt.
 */
@WebMvcTest(OrderController.class)
@Import({OrderService.class, JacksonConfig.class})
class OrderApiContractTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DiningTableRepository tableRepository;
    @MockitoBean
    private MenuItemRepository menuItemRepository;
    @MockitoBean
    private OrderRepository orderRepository;

    private String getBody(String url) throws Exception {
        return mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    // ---------- khớp mock ----------

    @Test
    void getOrderMatchesMockFileExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable());
        when(orderRepository.findDetailById(7)).thenReturn(Optional.of(SampleOrders.od0007()));

        JSONAssert.assertEquals(SeedData.readMock("order.json"), getBody("/api/v1/orders/7"), JSONCompareMode.STRICT);
    }

    @Test
    void listOpenOrdersMatchesMockFileExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable());
        when(orderRepository.findDetailByStatus(OrderStatus.OPEN))
                .thenReturn(List.of(SampleOrders.od0007(), SampleOrders.od0008()));

        JSONAssert.assertEquals(SeedData.readMock("orders-open.json"),
                getBody("/api/v1/orders?status=OPEN"), JSONCompareMode.STRICT);
    }

    @Test
    void createOrderReturns201WithOrder() throws Exception {
        DiningTable b03 = SeedData.tables(Set.of()).get(2);
        when(tableRepository.findByIdForUpdate(3)).thenReturn(Optional.of(b03));
        when(menuItemRepository.findAllById(anyCollection())).thenAnswer(inv -> {
            Collection<Integer> ids = inv.getArgument(0);
            return SeedData.menuItems().stream().filter(m -> ids.contains(m.getId())).toList();
        });
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(9);
            o.getItems().get(0).setId(17);
            o.getItems().get(1).setId(18);
            return o;
        });

        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        {"tableId":3,"waiterName":"Thịnh","note":"",
                         "items":[{"menuItemId":2,"quantity":1,"note":""},{"menuItemId":13,"quantity":1}]}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Đã mở order OD-0009 cho Bàn 03"))
                .andExpect(jsonPath("$.data.orderCode").value("OD-0009"))
                .andExpect(jsonPath("$.data.table.code").value("B03"))
                .andExpect(jsonPath("$.data.items[1].note").value(""))
                .andExpect(jsonPath("$.data.itemCount").value(2))
                .andExpect(jsonPath("$.data.total").value(80000));
    }

    // ---------- validation ----------

    private void expect400(String url, String body, String expectedMessage) throws Exception {
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString(expectedMessage)));
    }

    @Test
    void emptyItemsRejected() throws Exception {
        expect400("/api/v1/orders", "{\"tableId\":5,\"waiterName\":\"Thịnh\",\"items\":[]}",
                "Dữ liệu không hợp lệ: items không được rỗng");
        verify(tableRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void quantityZeroRejected() throws Exception {
        expect400("/api/v1/orders",
                "{\"tableId\":5,\"waiterName\":\"Thịnh\",\"items\":[{\"menuItemId\":1,\"quantity\":0}]}",
                "items[0].quantity phải từ 1 đến 50");
    }

    @Test
    void quantityOver50Rejected() throws Exception {
        expect400("/api/v1/orders/7/items", "{\"items\":[{\"menuItemId\":1,\"quantity\":51}]}",
                "items[0].quantity phải từ 1 đến 50");
    }

    @Test
    void missingTableIdAndBlankWaiterRejected() throws Exception {
        expect400("/api/v1/orders", "{\"waiterName\":\"  \",\"items\":[{\"menuItemId\":1,\"quantity\":1}]}",
                "tableId là bắt buộc");
        expect400("/api/v1/orders", "{\"tableId\":5,\"waiterName\":\"  \",\"items\":[{\"menuItemId\":1,\"quantity\":1}]}",
                "waiterName không được rỗng");
    }

    @Test
    void waiterNameTooLongRejected() throws Exception {
        String longName = "a".repeat(51);
        expect400("/api/v1/orders",
                "{\"tableId\":5,\"waiterName\":\"" + longName + "\",\"items\":[{\"menuItemId\":1,\"quantity\":1}]}",
                "waiterName tối đa 50 ký tự");
    }

    @Test
    void tooManyItemsRejected() throws Exception {
        String items = String.join(",", java.util.Collections.nCopies(31, "{\"menuItemId\":1,\"quantity\":1}"));
        expect400("/api/v1/orders/7/items", "{\"items\":[" + items + "]}", "items tối đa 30 món");
    }

    @Test
    void missingMenuItemIdRejected() throws Exception {
        expect400("/api/v1/orders/7/items", "{\"items\":[{\"quantity\":1}]}", "items[0].menuItemId là bắt buộc");
    }

    @Test
    void payWithInvalidOrMissingMethodRejected() throws Exception {
        expect400("/api/v1/orders/7/pay", "{\"paymentMethod\":\"BITCOIN\"}",
                "Dữ liệu không hợp lệ: paymentMethod phải là một trong (CASH, TRANSFER)");
        expect400("/api/v1/orders/7/pay", "{}", "Dữ liệu không hợp lệ: paymentMethod là bắt buộc");
        expect400("/api/v1/orders/7/pay", "", "Dữ liệu không hợp lệ: body phải là JSON hợp lệ");
        verify(orderRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void payReturns200WithPaidOrder() throws Exception {
        Order od7 = SampleOrders.od0007();
        when(orderRepository.findByIdForUpdate(7)).thenReturn(Optional.of(od7));
        when(tableRepository.findByIdForUpdate(5)).thenReturn(Optional.of(od7.getTable()));

        mvc.perform(post("/api/v1/orders/7/pay").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentMethod\":\"CASH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã thanh toán order OD-0007"))
                .andExpect(jsonPath("$.data.status").value("PAID"))
                .andExpect(jsonPath("$.data.paymentMethod").value("CASH"))
                .andExpect(jsonPath("$.data.paidAt").value(org.hamcrest.Matchers.matchesPattern(
                        "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")));
    }

    @Test
    void payAlreadyPaidReturns409() throws Exception {
        Order od7 = SampleOrders.od0007();
        od7.setStatus(OrderStatus.PAID);
        when(orderRepository.findByIdForUpdate(7)).thenReturn(Optional.of(od7));

        mvc.perform(post("/api/v1/orders/7/pay").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentMethod\":\"CASH\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("ORDER_ALREADY_PAID"))
                .andExpect(jsonPath("$.message").value("Order OD-0007 đã được thanh toán"));
    }

    @Test
    void invalidStatusQueryRejected() throws Exception {
        mvc.perform(get("/api/v1/orders").param("status", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ: status phải là một trong (OPEN, PAID)"));
    }

    @Test
    void unknownOrderReturns404() throws Exception {
        when(orderRepository.findDetailById(99)).thenReturn(Optional.empty());

        mvc.perform(get("/api/v1/orders/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Không tìm thấy order 99"));
    }

    @Test
    void occupiedTableReturns409MatchingMock() throws Exception {
        assumeTrue(SeedData.mockAvailable());
        when(tableRepository.findByIdForUpdate(5)).thenReturn(Optional.of(SeedData.tables(Set.of(5)).get(4)));

        String body = mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableId\":5,\"waiterName\":\"Tú\",\"items\":[{\"menuItemId\":1,\"quantity\":1}]}"))
                .andExpect(status().isConflict())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JSONAssert.assertEquals(SeedData.readMock("error-table-occupied.json"), body, JSONCompareMode.STRICT);
    }
}
