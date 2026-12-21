package com.equiprent.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class Phase4AuthenticationTest {
    @Autowired MockMvc mvc;
    @Autowired JsonMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired com.equiprent.security.jwt.JwtAccessTokenService jwt;
    @Autowired com.equiprent.user.UserRepository users;
    private static final String PASSWORD = "Test-only-long-password-123";
    private String register() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("name","Test User","email",email,"password",PASSWORD))))
                .andExpect(status().isCreated());
        return email;
    }
    private String login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("email",email,"password",password))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andReturn().getResponse().getContentAsString();
    }
    @Test void loginAndAccessProfileWithBearerToken() throws Exception {
        var result = json.readTree(login(register(),PASSWORD));
        mvc.perform(get("/api/v1/users/me").header("Authorization","Bearer "+result.get("accessToken").asString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.passwordHash").doesNotExist());
    }
    @Test void apiRequiresRealActiveSession() throws Exception {
        String email=register();
        var user=users.findByEmail(email).orElseThrow();
        String standalone=jwt.generateAccessToken(user.getId(),user.getRole());
        mvc.perform(get("/api/v1/users/me").header("Authorization","Bearer "+standalone))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/me")).andExpect(status().isUnauthorized());
        var tokens=json.readTree(login(email,PASSWORD));
        jdbc.update("UPDATE users SET account_status='SUSPENDED' WHERE id=?",user.getId());
        mvc.perform(get("/api/v1/users/me").header("Authorization","Bearer "+tokens.get("accessToken").asString()))
                .andExpect(status().isUnauthorized());
    }
    @Test void invalidCredentialsAreGeneric() throws Exception {
        String email=register();
        mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("email",email,"password","not-correct"))))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("Invalid email or password."));
    }
    @Test void refreshRotationAndReplayRevokesSession() throws Exception {
        var first=json.readTree(login(register(),PASSWORD));
        String old=first.get("refreshToken").asString();
        String rotated=mvc.perform(post("/api/v1/auth/refresh").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("refreshToken",old))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var second=json.readTree(rotated);
        assertNotEquals(old,second.get("refreshToken").asString());
        mvc.perform(post("/api/v1/auth/refresh").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("refreshToken",old))))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/me").header("Authorization","Bearer "+second.get("accessToken").asString()))
                .andExpect(status().isUnauthorized());
    }
    @Test void logoutRevokesAccessAndRefresh() throws Exception {
        var tokens=json.readTree(login(register(),PASSWORD));
        String auth="Bearer "+tokens.get("accessToken").asString();
        mvc.perform(post("/api/v1/auth/logout").header("Authorization",auth))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/users/me").header("Authorization",auth)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/refresh").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("refreshToken",tokens.get("refreshToken").asString()))))
                .andExpect(status().isUnauthorized());
    }
}
