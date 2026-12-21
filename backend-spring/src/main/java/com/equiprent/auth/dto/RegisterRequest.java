package com.equiprent.auth.dto;

import com.equiprent.auth.validation.ValidPassword;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)

public record RegisterRequest(

        @NotBlank(message = "Name is required.")
        @Size(
                max = 100,
                message = "Name must not exceed 100 characters."
        )
        String name,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(
                max = 255,
                message = "Email must not exceed 255 characters."
        )
        String email,

        @NotBlank(message = "Password is required.")
        @ValidPassword
        String password,

        @Pattern(
                regexp = "^\\+[1-9][0-9]{7,14}$",
                message = "Enter a valid international phone number."
        )
        String phone

) {

    @Override
    public String toString() {

        return "RegisterRequest[REDACTED]";
    }
}