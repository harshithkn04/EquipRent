package com.equiprent.auth;

import com.equiprent.common.exception.BadRequestException;
import com.equiprent.user.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.Locale;

@Service
public class GoogleIdentityService {
    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final ChallengeService challenges;
    private final Clock clock;
    public GoogleIdentityService(JdbcTemplate jdbc,UserRepository users,UserProfileRepository profiles,
                                 ChallengeService challenges,Clock clock) {
        this.jdbc=jdbc;this.users=users;this.profiles=profiles;this.challenges=challenges;this.clock=clock;
    }

    // Only call after the Spring Security Google OIDC flow has validated the ID token.
    @Transactional
    public String complete(String subject,String email,boolean emailVerified,String name) {
        if (subject==null||subject.isBlank()||subject.length()>255||email==null||email.isBlank()
                ||email.length()>255||!emailVerified) throw invalid();
        String normalized=email.strip().toLowerCase(Locale.ROOT);
        var ids=jdbc.query("SELECT user_id FROM user_identities WHERE provider='GOOGLE' AND provider_subject=?",
                (rs,n)->rs.getLong(1),subject);
        if(!ids.isEmpty()) {
            User user=users.lockById(ids.getFirst()).orElseThrow(GoogleIdentityService::invalid);
            if(user.getAccountStatus()!=AccountStatus.ACTIVE) throw invalid();
            // Never silently change an existing local email based on a provider account change.
            if(!user.getEmail().equals(normalized)) throw invalid();
            return challenges.googleExchangeCode(user);
        }
        // No automatic linking to an existing local email account.
        if(users.existsByEmail(normalized)) throw invalid();
        String display=name==null||name.isBlank()?"EquipRent user":name.strip();
        if(display.length()>100) display=display.substring(0,100);
        User user=new User(display,normalized,null,null,UserRole.USER,AccountStatus.ACTIVE);
        user.verifyEmail();
        try {
            users.saveAndFlush(user);
            profiles.saveAndFlush(new UserProfile(user,null,null,null,null));
            jdbc.update("INSERT INTO user_identities(user_id,provider,provider_subject,created_at) VALUES(?,?,?,?)",
                    user.getId(),"GOOGLE",subject,SqlTime.utc(clock.instant()));
        } catch(DataIntegrityViolationException ex) { throw invalid(); }
        return challenges.googleExchangeCode(user);
    }
    private static BadRequestException invalid() { return new BadRequestException("Google sign-in could not be completed."); }
}
