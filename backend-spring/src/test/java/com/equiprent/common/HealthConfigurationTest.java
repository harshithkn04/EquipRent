
package com.equiprent.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.application.name=equiprent-test")
@AutoConfigureMockMvc
class HealthConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnConfiguredApplicationName() throws Exception {

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application")
                        .value("equiprent-test"))
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
