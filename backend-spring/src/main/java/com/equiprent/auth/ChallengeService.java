package com.equiprent.auth;

import com.equiprent.auth.dto.SessionResponse;
import com.equiprent.common.exception.BadRequestException;
import com.equiprent.common.exception.TooManyRequestsException;
import com.equiprent.user.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

@Service
public class ChallengeService {
    private static final String EMAIL="EMAIL_VERIFY", PHONE="PHONE_VERIFY",
            RESET="PASSWORD_RESET", GOOGLE="GOOGLE_EXCHANGE";
    private static final Duration COOLDOWN=Duration.ofSeconds(60);
    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final TokenSecrets secrets;
    private final VerificationDelivery delivery;
    private final PasswordEncoder passwords;
    private final SessionService sessions;
    private final Clock clock;
    public ChallengeService(JdbcTemplate jdbc,UserRepository users,TokenSecrets secrets,VerificationDelivery delivery,
                            PasswordEncoder passwords,SessionService sessions,Clock clock) {
        this.jdbc=jdbc; this.users=users; this.secrets=secrets; this.delivery=delivery;
        this.passwords=passwords; this.sessions=sessions; this.clock=clock;
    }
    @Transactional
    public void sendEmail(long userId) {
        User user=active(userId);
        if (user.isEmailVerified()) return;
        String raw=secrets.randomToken();
        insert(user,EMAIL,secrets.hash(raw),Duration.ofMinutes(30),true);
        delivery.deliver(EMAIL,user.getEmail(),raw);
    }
    @Transactional
    public void verifyEmail(String raw) {
        User user=consume(raw,EMAIL);
        user.verifyEmail();
    }
    @Transactional
    public void sendPhone(long userId) {
        User user=active(userId);
        if (user.getPhone()==null) throw new BadRequestException("Set a mobile number first.");
        if (user.isPhoneVerified()) return;
        String code=secrets.otp();
        // Prevent an extremely unlikely duplicate OTP hash for the same user/phone.
        while (exists(PHONE,secrets.otpHash(userId,user.getPhone(),code))) code=secrets.otp();
        insert(user,PHONE,secrets.otpHash(userId,user.getPhone(),code),Duration.ofMinutes(5),true);
        delivery.deliver(PHONE,user.getPhone(),code);
    }
    @Transactional(noRollbackFor=BadRequestException.class)
    public void verifyPhone(long userId,String code) {
        User user=active(userId);
        if (user.getPhone()==null) throw invalid();
        var rows=jdbc.query("""
                SELECT id,token_hash,expires_at,attempt_count FROM verification_tokens
                WHERE user_id=? AND purpose=? AND consumed_at IS NULL ORDER BY id DESC LIMIT 1 FOR UPDATE
                """,(rs,n)->new Challenge(rs.getLong("id"),rs.getString("token_hash"),
                        SqlTime.instant(rs.getObject("expires_at",LocalDateTime.class)),rs.getInt("attempt_count")),userId,PHONE);
        if (rows.isEmpty()) throw invalid();
        Challenge row=rows.getFirst();
        Instant now=clock.instant();
        if (!row.expires().isAfter(now)||row.attempts()>=5) throw invalid();
        if (!secrets.matches(row.hash(),secrets.otpHash(userId,user.getPhone(),code))) {
            jdbc.update("UPDATE verification_tokens SET attempt_count=attempt_count+1 WHERE id=?",row.id());
            if(row.attempts()+1>=5) markConsumed(row.id());
            throw invalid();
        }
        markConsumed(row.id());
        user.verifyPhone();
    }
    @Transactional
    public void forgotPassword(String email) {
        var candidate=users.lockByEmail(email.strip().toLowerCase(Locale.ROOT));
        if(candidate.isEmpty()) return;
        User user=candidate.get();
        if(user.getAccountStatus()!=AccountStatus.ACTIVE || !user.isEmailVerified() || user.getPasswordHash()==null) return;
        if(recent(user.getId(),RESET)) return; // do not disclose existence/cooldown
        String raw=secrets.randomToken();
        insert(user,RESET,secrets.hash(raw),Duration.ofMinutes(15),false);
        try {
            delivery.deliver(RESET,user.getEmail(),raw);
        } catch (RuntimeException ex) {
            // Keep the public response generic even if the delivery provider is unavailable.
            invalidate(user.getId(),RESET);
            org.slf4j.LoggerFactory.getLogger(ChallengeService.class)
                    .warn("Password reset delivery unavailable.");
        }
    }
    @Transactional
    public void resetPassword(String raw,String newPassword) {
        User user=consume(raw,RESET);
        user.replacePassword(passwords.encode(newPassword));
        invalidate(user.getId(),RESET);
        sessions.revokeAll(user.getId());
    }
    @Transactional
    public void changePassword(long userId,String current,String replacement) {
        User user=active(userId);
        if(user.getPasswordHash()==null || !passwords.matches(current,user.getPasswordHash()))
            throw new BadRequestException("Current password is incorrect.");
        user.replacePassword(passwords.encode(replacement));
        invalidate(userId,RESET);
        sessions.revokeAll(userId);
    }
    @Transactional
    public String googleExchangeCode(User user) {
        User locked=active(user.getId());
        String raw=secrets.randomToken();
        insert(locked,GOOGLE,secrets.hash(raw),Duration.ofMinutes(2),false);
        return raw;
    }
    @Transactional
    public SessionResponse exchangeGoogle(String raw) { return sessions.create(consume(raw,GOOGLE)); }

    private User consume(String raw,String purpose) {
        String hash=secrets.hash(raw);
        var ids=jdbc.query("SELECT user_id FROM verification_tokens WHERE purpose=? AND token_hash=?",
                (rs,n)->rs.getLong(1),purpose,hash);
        if(ids.isEmpty()) throw invalid();
        User user=active(ids.getFirst());
        var rows=jdbc.query("""
                SELECT id,token_hash,expires_at,attempt_count FROM verification_tokens
                WHERE purpose=? AND token_hash=? AND user_id=? AND consumed_at IS NULL FOR UPDATE
                """,(rs,n)->new Challenge(rs.getLong("id"),rs.getString("token_hash"),
                        SqlTime.instant(rs.getObject("expires_at",LocalDateTime.class)),rs.getInt("attempt_count")),
                purpose,hash,user.getId());
        if(rows.isEmpty()||!rows.getFirst().expires().isAfter(clock.instant())) throw invalid();
        markConsumed(rows.getFirst().id());
        return user;
    }
    private void insert(User user,String purpose,String hash,Duration ttl,boolean cooldown) {
        if(cooldown&&recent(user.getId(),purpose)) throw new TooManyRequestsException();
        invalidate(user.getId(),purpose);
        Instant now=clock.instant();
        jdbc.update("INSERT INTO verification_tokens(user_id,purpose,token_hash,expires_at,created_at) VALUES(?,?,?,?,?)",
                user.getId(),purpose,hash,SqlTime.utc(now.plus(ttl)),SqlTime.utc(now));
    }
    private void invalidate(long userId,String purpose) {
        jdbc.update("UPDATE verification_tokens SET consumed_at=? WHERE user_id=? AND purpose=? AND consumed_at IS NULL",
                SqlTime.utc(clock.instant()),userId,purpose);
    }
    private boolean recent(long userId,String purpose) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM verification_tokens WHERE user_id=? AND purpose=? AND created_at>?",
                Long.class,userId,purpose,SqlTime.utc(clock.instant().minus(COOLDOWN)))>0;
    }
    private boolean exists(String purpose,String hash) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM verification_tokens WHERE purpose=? AND token_hash=?",Long.class,purpose,hash)>0;
    }
    private void markConsumed(long id) {
        jdbc.update("UPDATE verification_tokens SET consumed_at=? WHERE id=?",SqlTime.utc(clock.instant()),id);
    }
    private User active(long id) {
        return users.lockById(id).filter(u->u.getAccountStatus()==AccountStatus.ACTIVE).orElseThrow(ChallengeService::invalid);
    }
    private static BadRequestException invalid() { return new BadRequestException("Invalid or expired verification code."); }
    private record Challenge(long id,String hash,Instant expires,int attempts) {}
}
