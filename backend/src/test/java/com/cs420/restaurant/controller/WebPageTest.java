package com.cs420.restaurant.controller;

import com.cs420.restaurant.config.JacksonConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Back-end phục vụ trang Web Thu ngân (thư mục web/ ở gốc repo) tại "/". */
@WebMvcTest(HealthController.class)
@Import(JacksonConfig.class)
class WebPageTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void rootOpensCashierPage() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
        mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("./js/app.js")));
    }

    @Test
    void staticFilesAreServedWithoutStaleCache() throws Exception {
        mvc.perform(get("/js/config.js"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(content().string(containsString("API_BASE_URL")));
    }

    @Test
    void unknownPathStillReturnsJsonEnvelope() throws Exception {
        mvc.perform(get("/khong-co.html"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }
}
