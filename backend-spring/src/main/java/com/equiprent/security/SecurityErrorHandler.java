package com.equiprent.security;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class SecurityErrorHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    public SecurityErrorHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    // 401 - Unauthenticated request
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        writeProblem(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Authentication is required to access this resource."
        );
    }

    // 403 - Insufficient permissions
    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException {

        writeProblem(
                request,
                response,
                HttpStatus.FORBIDDEN,
                "You do not have permission to access this resource."
        );
    }

    // Reusable Problem Details response
    private void writeProblem(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String detail)
            throws IOException {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(status, detail);

        problemDetail.setType(URI.create("about:blank"));

        problemDetail.setInstance(
                URI.create(request.getRequestURI())
        );

        response.setStatus(status.value());

        response.setContentType(
                MediaType.APPLICATION_PROBLEM_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        response.getWriter().write(
                jsonMapper.writeValueAsString(problemDetail)
        );
    }
}