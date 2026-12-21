package com.equiprent.auth.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.charset.StandardCharsets;

public class BCryptPasswordLengthValidator
        implements ConstraintValidator<BCryptPasswordLength, String> {

    private static final int MAX_PASSWORD_BYTES = 72;

    @Override
    public boolean isValid(
            String password,
            ConstraintValidatorContext context) {

        if (password == null) {
            return true;
        }

        if (password.length() > MAX_PASSWORD_BYTES) {
            return false;
        }

        return password
                .getBytes(StandardCharsets.UTF_8)
                .length <= MAX_PASSWORD_BYTES;
    }
}