package com.equiprent.auth;

import com.equiprent.auth.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class VerificationController {
    private final ChallengeService challenges;
    public VerificationController(ChallengeService challenges) { this.challenges=challenges; }
    @PostMapping("/email/send-verification")
    public ResponseEntity<Void> sendEmail(@AuthenticationPrincipal Jwt jwt) {
        challenges.sendEmail(id(jwt)); return ResponseEntity.accepted().build();
    }
    @PostMapping(value="/email/verify",consumes="application/json")
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody TokenRequest request) {
        challenges.verifyEmail(request.token()); return ResponseEntity.noContent().build();
    }
    @PostMapping("/phone/send-otp")
    public ResponseEntity<Void> sendPhone(@AuthenticationPrincipal Jwt jwt) {
        challenges.sendPhone(id(jwt)); return ResponseEntity.accepted().build();
    }
    @PostMapping(value="/phone/verify-otp",consumes="application/json")
    public ResponseEntity<Void> verifyPhone(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody PhoneOtpRequest request) {
        challenges.verifyPhone(id(jwt),request.code()); return ResponseEntity.noContent().build();
    }
    @PostMapping(value="/forgot-password",consumes="application/json")
    public ResponseEntity<Map<String,String>> forgot(@Valid @RequestBody ForgotPasswordRequest request) {
        challenges.forgotPassword(request.email());
        return ResponseEntity.accepted().body(Map.of("message","If the account is eligible, reset instructions will be delivered."));
    }
    @PostMapping(value="/reset-password",consumes="application/json")
    public ResponseEntity<Void> reset(@Valid @RequestBody PasswordResetRequest request) {
        challenges.resetPassword(request.token(),request.newPassword()); return ResponseEntity.noContent().build();
    }
    @PostMapping(value="/google/exchange",consumes="application/json")
    public ResponseEntity<SessionResponse> exchange(@Valid @RequestBody TokenRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(challenges.exchangeGoogle(request.token()));
    }
    private static long id(Jwt jwt) { return Long.parseLong(jwt.getSubject()); }
}
