package com.cs420.restaurant.common;

import com.cs420.restaurant.config.JacksonConfig;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.domain.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Kiểm tra GlobalExceptionHandler trả đúng khung JSON + HTTP status cho từng loại lỗi. */
@WebMvcTest(controllers = GlobalExceptionHandlerTest.DummyController.class)
@Import({GlobalExceptionHandlerTest.DummyController.class, JacksonConfig.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mvc;

    record DummyBody(@NotNull(message = "là bắt buộc") Integer tableId,
                     @NotEmpty(message = "không được rỗng") List<Integer> items,
                     PaymentMethod paymentMethod) {
    }

    @RestController
    @RequestMapping("/api/v1/test")
    static class DummyController {

        @GetMapping("/business")
        String business() {
            throw new BusinessException(ErrorCode.TABLE_OCCUPIED, "Bàn 05 đang có khách");
        }

        @PostMapping("/body")
        String body(@Valid @RequestBody DummyBody body) {
            return "ok";
        }

        @GetMapping("/enum")
        String enumParam(@RequestParam(required = false) OrderStatus status) {
            return "ok";
        }

        @GetMapping("/path/{id}")
        String path(@PathVariable Integer id) {
            return "ok";
        }

        @GetMapping("/boom")
        String boom() {
            throw new IllegalStateException("bất ngờ");
        }
    }

    @Test
    void businessExceptionMapsToItsHttpStatus() throws Exception {
        mvc.perform(get("/api/v1/test/business"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("TABLE_OCCUPIED"))
                .andExpect(jsonPath("$.message").value("Bàn 05 đang có khách"))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void beanValidationReturns400WithFieldName() throws Exception {
        mvc.perform(post("/api/v1/test/body").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableId\":5,\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ: items không được rỗng"));
    }

    @Test
    void invalidEnumInBodyListsAllowedValues() throws Exception {
        mvc.perform(post("/api/v1/test/body").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableId\":5,\"items\":[1],\"paymentMethod\":\"BITCOIN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(
                        "Dữ liệu không hợp lệ: paymentMethod phải là một trong (CASH, TRANSFER)"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/v1/test/body").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void invalidEnumQueryParamReturns400() throws Exception {
        mvc.perform(get("/api/v1/test/enum").param("status", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ: status phải là một trong (OPEN, PAID)"));
    }

    @Test
    void nonNumericPathVariableReturns400() throws Exception {
        mvc.perform(get("/api/v1/test/path/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("id")));
    }

    @Test
    void unknownUrlReturns404Envelope() throws Exception {
        mvc.perform(get("/api/v1/khong-co"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    @Test
    void wrongMethodReturns400() throws Exception {
        mvc.perform(post("/api/v1/test/business"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void unexpectedExceptionReturns500WithoutLeakingDetails() throws Exception {
        mvc.perform(get("/api/v1/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Lỗi hệ thống, vui lòng thử lại"));
    }
}
