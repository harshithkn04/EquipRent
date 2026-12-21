package com.equiprent.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private final SecurityErrorHandler securityErrorHandler;

    public SecurityConfiguration(
            SecurityErrorHandler securityErrorHandler) {

        this.securityErrorHandler = securityErrorHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        var registrationMatcher =
                PathPatternRequestMatcher.withDefaults()
                        .matcher(
                            HttpMethod.POST,
                            "/api/v1/auth/register"
                        );

        http
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .csrf(csrf -> csrf
                .ignoringRequestMatchers(registrationMatcher)
            )

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .logout(AbstractHttpConfigurer::disable)

            .requestCache(AbstractHttpConfigurer::disable)

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler)
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/health"
                ).permitAll()

                .requestMatchers(registrationMatcher)
                .permitAll()

                .requestMatchers("/api/v1/admin/**")
                .hasRole("ADMIN")

                .anyRequest()
                .authenticated()
            );

        return http.build();
    }
}