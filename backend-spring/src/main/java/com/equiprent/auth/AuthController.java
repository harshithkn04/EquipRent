package com.equiprent.auth;

import com.equiprent.auth.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final LoginService login;
    private final SessionService sessions;
    public AuthController(LoginService login,SessionService sessions) { this.login=login; this.sessions=sessions; }
    @PostMapping(value="/login",consumes="application/json")
    public ResponseEntity<SessionResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(login.login(request));
    }
    @PostMapping(value="/refresh",consumes="application/json")
    public ResponseEntity<SessionResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(sessions.refresh(request.refreshToken()));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        sessions.logout(Long.parseLong(jwt.getSubject()),jwt.getClaimAsString("sid"));
        return ResponseEntity.noContent().build();
    }
}
