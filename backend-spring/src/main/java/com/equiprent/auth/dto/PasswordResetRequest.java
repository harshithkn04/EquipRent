package com.equiprent.auth.dto;
import com.equiprent.auth.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record PasswordResetRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{43}") String token,
                                   @NotBlank @ValidPassword String newPassword) {
    @Override public String toString() { return "PasswordResetRequest[REDACTED]"; }
}
