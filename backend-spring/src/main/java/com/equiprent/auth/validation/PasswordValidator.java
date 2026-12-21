package com.equiprent.auth.validation;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator
        implements ConstraintValidator<ValidPassword, String> {

    private static final int MIN_CHARACTERS = 15;
    private static final int MAX_BYTES = 72;

    @Override
    public boolean isValid(
            String password,
            ConstraintValidatorContext context) {

        if (password == null) {
            return true;
        }

        int characterCount = password.codePointCount(
                0,
                password.length()
        );

        int byteCount = password
                .getBytes(StandardCharsets.UTF_8)
                .length;

        return characterCount >= MIN_CHARACTERS
                && byteCount <= MAX_BYTES;
    }
}