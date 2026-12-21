package com.equiprent.auth;

import com.equiprent.auth.dto.LoginRequest;
import com.equiprent.auth.dto.SessionResponse;
import com.equiprent.common.exception.UnauthorizedException;
import com.equiprent.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class LoginService {
    private final AuthenticationManager authentication;
    private final UserRepository users;
    private final SessionService sessions;
    public LoginService(AuthenticationManager authentication,UserRepository users,SessionService sessions) {
        this.authentication=authentication; this.users=users; this.sessions=sessions;
    }

    @Transactional
    public SessionResponse login(LoginRequest request) {
        String email=request.email().strip().toLowerCase(Locale.ROOT);
        var user=users.lockByEmail(email);
        try {
            authentication.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email,request.password()));
        } catch (AuthenticationException ex) {
            throw invalidCredentials();
        }
        return sessions.create(user.orElseThrow(LoginService::invalidCredentials));
    }
    private static UnauthorizedException invalidCredentials() { return new UnauthorizedException("Invalid email or password."); }
}
