package com.equiprent.common.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "USER")
@Import(RequestValidationTest.TestController.class)
class RequestValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnFieldErrorsForInvalidRequest() throws Exception {

        String request = """
                {
                    "title": "",
                    "quantity": 0
                }
                """;

        mockMvc.perform(post("/api/v1/test/validation").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.fieldErrors.title[0]")
                        .value("Equipment title is required."))
                .andExpect(jsonPath("$.fieldErrors.quantity[0]")
                        .value("Quantity must be greater than zero."))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail")
                        .value("Request validation failed."))
                .andExpect(jsonPath("$.instance")
                        .value("/api/v1/test/validation"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void shouldAcceptValidRequest() throws Exception {

        String request = """
                {
                    "title": "Power Drill",
                    "quantity": 2
                }
                """;

        mockMvc.perform(post("/api/v1/test/validation").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Power Drill"))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @TestComponent
    @RestController
    static class TestController {

        @PostMapping("/api/v1/test/validation")
        public ValidationRequest validate(
                @Valid @RequestBody ValidationRequest request) {

            return request;
        }
    }

    record ValidationRequest(

            @NotBlank(message = "Equipment title is required.")
            String title,

            @NotNull(message = "Quantity is required.")
            @Positive(message = "Quantity must be greater than zero.")
            Integer quantity

    ) {}
}
