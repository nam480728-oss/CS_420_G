package com.cs420.restaurant.controller;

import com.cs420.restaurant.config.JacksonConfig;
import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.repository.MenuItemRepository;
import com.cs420.restaurant.service.MenuItemService;
import com.cs420.restaurant.support.SeedData;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test hợp đồng: repository trả 15 món theo thứ tự lộn xộn, service phải sắp lại
 * Món chính → Món phụ → Đồ uống rồi theo id, và JSON khớp STRICT với docs/mock/menu-items.json.
 */
@WebMvcTest(MenuItemController.class)
@Import({MenuItemService.class, JacksonConfig.class})
class MenuItemApiContractTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private MenuItemRepository menuItemRepository;

    @Test
    void getMenuItemsSortedAndMatchesMockFileExactly() throws Exception {
        assumeTrue(SeedData.mockAvailable(), "Không có docs/mock (ví dụ khi build trong Docker)");

        List<MenuItem> shuffled = new ArrayList<>(SeedData.menuItems());
        Collections.shuffle(shuffled, new Random(42));
        when(menuItemRepository.findAll(any(Sort.class))).thenReturn(shuffled);

        String body = mvc.perform(get("/api/v1/menu-items"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JSONAssert.assertEquals(SeedData.readMock("menu-items.json"), body, JSONCompareMode.STRICT);
    }

    @Test
    void unknownCategoryGoesLast() throws Exception {
        MenuItem odd = new MenuItem();
        odd.setId(99);
        odd.setName("Món lạ");
        odd.setCategory("Tráng miệng");
        odd.setPrice(20000L);
        odd.setAvailable(true);
        List<MenuItem> items = new ArrayList<>(SeedData.menuItems());
        items.add(0, odd);
        when(menuItemRepository.findAll(any(Sort.class))).thenReturn(items);

        mvc.perform(get("/api/v1/menu-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(16))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[15].id").value(99))
                .andExpect(jsonPath("$.data[15].category").value("Tráng miệng"));
    }
}
