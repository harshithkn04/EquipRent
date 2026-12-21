package com.equiprent.auth.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidLoginRequest() {

        LoginRequest request = new LoginRequest(
                "demo@example.test",
                "Demo-rental-test-password"
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {

        LoginRequest request = new LoginRequest(
                "invalid-email",
                "Demo-rental-test-password"
        );

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("email"))
        );
    }

    @Test
    void shouldRejectBlankCredentials() {

        LoginRequest request = new LoginRequest("", "");

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("email")
        ));

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("password")
        ));
    }

    @Test
    void shouldRejectNullCredentials() {

        LoginRequest request = new LoginRequest(null, null);

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("email")
        ));

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("password")
        ));
    }

    @Test
    void shouldRejectPasswordExceedingBcryptByteLimit() {

        LoginRequest request = new LoginRequest(
                "demo@example.test",
                "a".repeat(73)
        );

        assertTrue(validator.validate(request)
                .stream()
                .anyMatch(violation ->
                        violation.getPropertyPath()
                                .toString()
                                .equals("password")
                ));
    }

    @Test
    void shouldValidateUnicodePasswordByteLength() {

        LoginRequest validRequest = new LoginRequest(
                "demo@example.test",
                "\u20AC".repeat(24)
        );

        LoginRequest invalidRequest = new LoginRequest(
                "demo@example.test",
                "\u20AC".repeat(25)
        );

        assertTrue(validator.validate(validRequest).isEmpty());

        assertTrue(validator.validate(invalidRequest)
                .stream()
                .anyMatch(violation ->
                        violation.getPropertyPath()
                                .toString()
                                .equals("password")
                ));
    }

    @Test
    void shouldNotExposeCredentialsInToString() {

        LoginRequest request = new LoginRequest(
                "demo@example.test",
                "Demo-rental-test-password"
        );

        String output = request.toString();

        assertFalse(output.contains(request.email()));
        assertFalse(output.contains(request.password()));
    }

    @Test
    void shouldNotEnforceRegistrationPasswordMinimum() {

        LoginRequest request = new LoginRequest(
                "demo@example.test",
                "OldPass123"
        );

        assertTrue(validator.validate(request).isEmpty());
    }
}