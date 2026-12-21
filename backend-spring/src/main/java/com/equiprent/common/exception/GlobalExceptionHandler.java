package com.equiprent.common.exception;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Handle unknown API endpoints - 404
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problemDetail = buildProblem(
                status,
                "The requested resource was not found."
        );

        return handleExceptionInternal(
                ex, problemDetail, headers, status, request
        );
    }

    // Handle request DTO validation failures - 400
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, List<String>> fieldErrors =
                new LinkedHashMap<>();

        for (FieldError fieldError :
                ex.getBindingResult().getFieldErrors()) {

            String field = fieldError.getField();
            String message = fieldError.getDefaultMessage();

            fieldErrors
                    .computeIfAbsent(field, key -> new ArrayList<>())
                    .add(message != null ? message : "Invalid value.");
        }

        ProblemDetail problemDetail = buildProblem(
                status,
                "Request validation failed."
        );

        problemDetail.setProperty("fieldErrors", fieldErrors);

        return handleExceptionInternal(
                ex, problemDetail, headers, status, request
        );
    }

    // Handle missing resources - 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFoundException(
            ResourceNotFoundException ex) {

        return buildProblem(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    // Handle invalid business requests - 400
    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequestException(
            BadRequestException ex) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    // Handle business conflicts - 409
    @ExceptionHandler(ResourceConflictException.class)
    public ProblemDetail handleResourceConflictException(
            ResourceConflictException ex) {

        return buildProblem(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedException ex) {
        return buildProblem(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ProblemDetail handleRateLimit(TooManyRequestsException ex) {
        return buildProblem(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(org.springframework.security.access.AccessDeniedException ex) {
        return buildProblem(HttpStatus.FORBIDDEN, "You do not have permission to access this resource.");
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            org.springframework.http.converter.HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(ex, buildProblem(status, "Invalid request body."), headers, status, request);
    }

    // Handle unexpected server errors - 500
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {

        LOGGER.error(
                "Unexpected error while processing request: {}", ex.getClass().getSimpleName()
        );

        return buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later."
        );
    }

    // Reusable method for standardized error responses
    private ProblemDetail buildProblem(
            HttpStatusCode status,
            String detail) {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(status, detail);

        problemDetail.setType(URI.create("about:blank"));

        return problemDetail;
    }
}