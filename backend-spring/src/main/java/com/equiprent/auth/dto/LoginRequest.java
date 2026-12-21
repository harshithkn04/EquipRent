package com.equiprent.auth.dto;

import com.equiprent.auth.validation.BCryptPasswordLength;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LoginRequest(

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(
            max = 255,
            message = "Email must not exceed 255 characters."
        )
        String email,

        @NotBlank(message = "Password is required.")
        @BCryptPasswordLength
        String password

) {

    @Override
    public String toString() {
        return "LoginRequest[REDACTED]";
    }
}