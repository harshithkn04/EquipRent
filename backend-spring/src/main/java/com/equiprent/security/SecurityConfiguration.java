package com.equiprent.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.core.annotation.Order;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    private final SecurityErrorHandler errors;
    private final SessionJwtAuthenticationConverter converter;
    public SecurityConfiguration(SecurityErrorHandler errors,SessionJwtAuthenticationConverter converter) {
        this.errors=errors; this.converter=converter;
    }
    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // REST API accepts explicit bearer/JSON credentials only, never session-cookie authentication.
        // OAuth navigation uses a separate security chain with normal CSRF protection.
        http.securityMatcher(PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
            .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .requestCache(AbstractHttpConfigurer::disable)
            .exceptionHandling(ex->ex.authenticationEntryPoint(errors).accessDeniedHandler(errors))
            .oauth2ResourceServer(oauth->oauth.authenticationEntryPoint(errors).accessDeniedHandler(errors)
                    .jwt(jwt->jwt.jwtAuthenticationConverter(converter)))
            .authorizeHttpRequests(auth->auth
                    .requestMatchers(HttpMethod.GET,"/api/v1/health","/api/v1/users/*/public-profile","/api/v1/users/avatars/*").permitAll()
                    .requestMatchers(HttpMethod.POST,"/api/v1/auth/register","/api/v1/auth/login",
                            "/api/v1/auth/refresh","/api/v1/auth/forgot-password","/api/v1/auth/reset-password",
                            "/api/v1/auth/email/verify","/api/v1/auth/google/exchange").permitAll()
                    .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated());
        return http.build();
    }
    @Bean
    @Order(3)
    public SecurityFilterChain fallback(HttpSecurity http) throws Exception {
        http.formLogin(AbstractHttpConfigurer::disable).httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable).requestCache(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex->ex.authenticationEntryPoint(errors).accessDeniedHandler(errors))
                .authorizeHttpRequests(auth->auth.dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                        .anyRequest().denyAll());
        return http.build();
    }
}
