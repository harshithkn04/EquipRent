package com.equiprent.security;

import com.equiprent.auth.SessionService;
import com.equiprent.common.exception.UnauthorizedException;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;

@Component
public class SessionJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final SessionService sessions;
    public SessionJwtAuthenticationConverter(SessionService sessions) { this.sessions=sessions; }
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            long userId=Long.parseLong(jwt.getSubject());
            String sid=jwt.getClaimAsString("sid");
            if (userId<=0 || sid==null || !UUID.fromString(sid).toString().equals(sid))
                throw new IllegalArgumentException();
            // Do not authorize from stale token role claims. Recheck current account and session.
            var role=sessions.activeRole(userId,sid);
            return new JwtAuthenticationToken(jwt,List.of(new SimpleGrantedAuthority("ROLE_"+role.name())),
                    Long.toString(userId));
        } catch (IllegalArgumentException | UnauthorizedException ex) {
            throw new BadCredentialsException("Invalid or expired session.");
        }
    }
}
