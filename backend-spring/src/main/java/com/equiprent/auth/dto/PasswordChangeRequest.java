package com.equiprent.auth.dto;
import com.equiprent.auth.validation.BCryptPasswordLength;
import com.equiprent.auth.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
public record PasswordChangeRequest(@NotBlank @BCryptPasswordLength String currentPassword,
                                    @NotBlank @ValidPassword String newPassword) {
    @Override public String toString() { return "PasswordChangeRequest[REDACTED]"; }
}
