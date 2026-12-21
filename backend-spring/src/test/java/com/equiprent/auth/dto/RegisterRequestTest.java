package com.equiprent.auth.dto;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterRequestTest {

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
    void shouldAcceptValidRegistrationWithoutPhone() {

        RegisterRequest request = new RegisterRequest(
                "Demo User",
                "demo@example.test",
                "Demo-rental-test-password",
                null
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidRegistrationFields() {

        RegisterRequest request = new RegisterRequest(
                "",
                "invalid-email",
                "short",
                "123"
        );

        Set<String> invalidFields = getInvalidFields(request);

        assertEquals(
                Set.of("name", "email", "password", "phone"),
                invalidFields
        );
    }

    @Test
    void shouldRejectPasswordsExceedingBcryptByteLimit() {

        RegisterRequest asciiRequest = new RegisterRequest(
                "Demo User",
                "demo@example.test",
                "a".repeat(73),
                null
        );

        RegisterRequest unicodeRequest = new RegisterRequest(
                "Demo User",
                "demo@example.test",
                "\u00e9".repeat(37),
                null
        );

        assertTrue(
                getInvalidFields(asciiRequest).contains("password")
        );

        assertTrue(
                getInvalidFields(unicodeRequest).contains("password")
        );
    }

    @Test
    void shouldRejectShortUnicodePassword() {

        RegisterRequest request = new RegisterRequest(
                "Demo User",
                "demo@example.test",
                "\uD83D\uDE00".repeat(8),
                null
        );

        assertTrue(
                getInvalidFields(request).contains("password")
        );
    }

    @Test
    void shouldNotExposePasswordInToString() {

        String password = "Demo-rental-test-password";

        RegisterRequest request = new RegisterRequest(
                "Demo User",
                "demo@example.test",
                password,
                null
        );

        assertFalse(request.toString().contains(password));
    }

    private Set<String> getInvalidFields(
            RegisterRequest request) {

        return validator.validate(request)
                .stream()
                .map(violation ->
                        violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}