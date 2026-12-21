package com.equiprent.auth;

import com.equiprent.auth.dto.SessionResponse;
import com.equiprent.common.exception.UnauthorizedException;
import com.equiprent.security.jwt.JwtAccessTokenService;
import com.equiprent.security.jwt.JwtProperties;
import com.equiprent.user.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class SessionService {
    private static final Duration SESSION_TTL = Duration.ofDays(7);
    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final TokenSecrets secrets;
    private final JwtAccessTokenService jwt;
    private final JwtProperties properties;
    private final Clock clock;

    public SessionService(JdbcTemplate jdbc, UserRepository users, TokenSecrets secrets,
                          JwtAccessTokenService jwt, JwtProperties properties, Clock clock) {
        this.jdbc=jdbc; this.users=users; this.secrets=secrets; this.jwt=jwt;
        this.properties=properties; this.clock=clock;
    }

    // Call only after successful authentication. User lock serializes password/session changes.
    @Transactional
    public SessionResponse create(User user) {
        User locked=users.lockById(user.getId()).orElseThrow(SessionService::invalid);
        if (locked.getAccountStatus()!=AccountStatus.ACTIVE) throw invalid();
        Instant now=clock.instant();
        String sid=UUID.randomUUID().toString();
        Instant expires=now.plus(SESSION_TTL);
        jdbc.update("INSERT INTO auth_sessions(id,user_id,expires_at,created_at) VALUES(?,?,?,?)",
                sid,locked.getId(),SqlTime.utc(expires),SqlTime.utc(now));
        return issue(locked,sid,expires,now);
    }

    // Replay revocation must commit, even when the request is rejected.
    @Transactional(noRollbackFor=UnauthorizedException.class)
    public SessionResponse refresh(String raw) {
        String hash=secrets.hash(raw);
        var result=jdbc.query("SELECT user_id,session_id FROM refresh_tokens WHERE token_hash=?",
                (rs,n)->new Ref(rs.getLong("user_id"),rs.getString("session_id")),hash);
        if (result.isEmpty()) throw invalid();
        Ref ref=result.getFirst();
        User user=users.lockById(ref.userId()).orElseThrow(SessionService::invalid);
        Instant now=clock.instant();
        var rows=jdbc.query("""
                SELECT t.revoked_at AS token_revoked,t.expires_at AS token_expires,
                       s.revoked_at AS session_revoked,s.expires_at AS session_expires
                FROM refresh_tokens t JOIN auth_sessions s ON s.id=t.session_id
                WHERE t.token_hash=? AND s.user_id=? FOR UPDATE
                """,(rs,n)->new State(rs.getObject("token_revoked")!=null,
                        SqlTime.instant(rs.getObject("token_expires",LocalDateTime.class)),
                        rs.getObject("session_revoked")!=null,
                        SqlTime.instant(rs.getObject("session_expires",LocalDateTime.class))),hash,user.getId());
        if (rows.isEmpty()) throw invalid();
        State state=rows.getFirst();
        if (state.tokenRevoked()) {
            revokeSession(ref.sessionId(),user.getId(),now);
            throw invalid();
        }
        if (state.sessionRevoked() || !state.tokenExpires().isAfter(now)
                || !state.sessionExpires().isAfter(now) || user.getAccountStatus()!=AccountStatus.ACTIVE) {
            throw invalid();
        }
        jdbc.update("UPDATE refresh_tokens SET revoked_at=? WHERE token_hash=? AND revoked_at IS NULL",
                SqlTime.utc(now),hash);
        return issue(user,ref.sessionId(),state.sessionExpires(),now);
    }

    @Transactional
    public void logout(long userId,String sid) {
        users.lockById(userId).orElseThrow(SessionService::invalid);
        revokeSession(sid,userId,clock.instant());
    }

    @Transactional
    public void revokeAll(long userId) {
        users.lockById(userId).orElseThrow(SessionService::invalid);
        LocalDateTime now=SqlTime.utc(clock.instant());
        jdbc.update("UPDATE auth_sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",now,userId);
        jdbc.update("UPDATE refresh_tokens SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",now,userId);
    }

    @Transactional(readOnly=true)
    public UserRole activeRole(long userId,String sid) {
        var roles=jdbc.query("""
                SELECT u.role FROM auth_sessions s JOIN users u ON u.id=s.user_id
                WHERE s.id=? AND s.user_id=? AND s.revoked_at IS NULL
                  AND s.expires_at>? AND u.account_status='ACTIVE'
                """,(rs,n)->UserRole.valueOf(rs.getString("role")),sid,userId,SqlTime.utc(clock.instant()));
        if (roles.isEmpty()) throw invalid();
        return roles.getFirst();
    }

    private SessionResponse issue(User user,String sid,Instant expires,Instant now) {
        String raw=secrets.randomToken();
        jdbc.update("INSERT INTO refresh_tokens(session_id,user_id,token_hash,expires_at,created_at) VALUES(?,?,?,?,?)",
                sid,user.getId(),secrets.hash(raw),SqlTime.utc(expires),SqlTime.utc(now));
        return new SessionResponse(jwt.generateAccessToken(user.getId(),user.getRole(),sid),raw,"Bearer",
                properties.accessTokenTtl().toSeconds(),user.getId(),user.getRole());
    }
    private void revokeSession(String sid,long userId,Instant now) {
        LocalDateTime ts=SqlTime.utc(now);
        jdbc.update("UPDATE auth_sessions SET revoked_at=? WHERE id=? AND user_id=? AND revoked_at IS NULL",ts,sid,userId);
        jdbc.update("UPDATE refresh_tokens SET revoked_at=? WHERE session_id=? AND user_id=? AND revoked_at IS NULL",ts,sid,userId);
    }
    private static UnauthorizedException invalid() { return new UnauthorizedException("Invalid or expired session."); }
    private record Ref(long userId,String sessionId) {}
    private record State(boolean tokenRevoked,Instant tokenExpires,boolean sessionRevoked,Instant sessionExpires) {}
}
