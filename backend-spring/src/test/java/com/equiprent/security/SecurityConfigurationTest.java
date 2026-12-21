package com.equiprent.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(SecurityConfigurationTest.TestController.class)
class SecurityConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldAllowAnonymousAccessToHealthEndpoint()
            throws Exception {

        mockMvc.perform(get("/api/v1/health")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectUnauthenticatedAccessToUserProfile()
            throws Exception {

        mockMvc.perform(get("/api/v1/security-test/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value(
                        "Authentication is required to access this resource."))
                .andExpect(jsonPath("$.instance").value(
                        "/api/v1/security-test/profile"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldAllowAuthenticatedUserToAccessOwnProfile()
            throws Exception {

        mockMvc.perform(get("/api/v1/security-test/profile"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldRejectNormalUserFromAdminEndpoint()
            throws Exception {

        mockMvc.perform(get("/api/v1/admin/test"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value(
                        "You do not have permission to access this resource."))
                .andExpect(jsonPath("$.instance").value(
                        "/api/v1/admin/test"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdministratorToAccessAdminEndpoint()
            throws Exception {

        mockMvc.perform(get("/api/v1/admin/test"))
                .andExpect(status().isOk());
    }

    @TestComponent
    @RestController
    static class TestController {

        @GetMapping("/api/v1/security-test/profile")
        public String getProfile() {
            return "User profile";
        }

        @GetMapping("/api/v1/admin/test")
        public String getAdminResource() {
            return "Admin resource";
        }
    }
}