package com.equiprent.common.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "USER")
@Import(BusinessExceptionHandlerTest.TestController.class)
class BusinessExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldHandleResourceNotFoundException() throws Exception {
        assertProblemDetails(
                "/api/v1/test/resource-not-found",
                404,
                "Not Found",
                "Equipment not found."
        );
    }

    @Test
    void shouldHandleBadRequestException() throws Exception {
        assertProblemDetails(
                "/api/v1/test/bad-request",
                400,
                "Bad Request",
                "Invalid rental dates."
        );
    }

    @Test
    void shouldHandleResourceConflictException() throws Exception {
        assertProblemDetails(
                "/api/v1/test/resource-conflict",
                409,
                "Conflict",
                "Equipment is already booked."
        );
    }
    @Test
void shouldHandleUnexpectedExceptionSafely() throws Exception {

    assertProblemDetails(
            "/api/v1/test/unexpected-error",
            500,
            "Internal Server Error",
            "An unexpected error occurred. Please try again later."
    );
}
    private void assertProblemDetails(
            String path,
            int expectedStatus,
            String expectedTitle,
            String expectedDetail) throws Exception {

        mockMvc.perform(get(path))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value(expectedTitle))
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.detail").value(expectedDetail))
                .andExpect(jsonPath("$.instance").value(path))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @TestComponent
    @RestController
    static class TestController {

        @GetMapping("/api/v1/test/resource-not-found")
        public void resourceNotFound() {
            throw new ResourceNotFoundException(
                    "Equipment not found.");
        }

        @GetMapping("/api/v1/test/bad-request")
        public void badRequest() {
            throw new BadRequestException(
                    "Invalid rental dates.");
        }

        @GetMapping("/api/v1/test/unexpected-error")
public void unexpectedError() {
    throw new IllegalStateException(
            "Internal diagnostic details must not be exposed."
    );
}

        @GetMapping("/api/v1/test/resource-conflict")
        public void resourceConflict() {
            throw new ResourceConflictException(
                    "Equipment is already booked.");
        }
    }
}