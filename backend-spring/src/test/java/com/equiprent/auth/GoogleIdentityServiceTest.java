package com.equiprent.auth;
import com.equiprent.common.exception.BadRequestException;
import com.equiprent.user.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest @ActiveProfiles("test") @Transactional
class GoogleIdentityServiceTest {
    @Autowired GoogleIdentityService google;
    @Autowired UserRepository users;
    @Autowired ChallengeService challenges;
    @Test void createsOAuthOnlyAccountAndReusesProviderSubject() {
        String subject=UUID.randomUUID().toString();
        String email=UUID.randomUUID()+"@example.test";
        String code=google.complete(subject,email,true,"Google Demo");
        assertNotNull(code);
        User user=users.findByEmail(email).orElseThrow();
        assertTrue(user.isEmailVerified());
        assertNull(user.getPasswordHash());
        assertEquals(UserRole.USER,user.getRole());
        assertNotNull(challenges.exchangeGoogle(code).accessToken());
        assertThrows(BadRequestException.class,()->challenges.exchangeGoogle(code));
        assertNotNull(google.complete(subject,email,true,"Google Demo"));
    }
    @Test void refusesUnverifiedEmailAndExistingPasswordAccount() {
        String email=UUID.randomUUID()+"@example.test";
        assertThrows(BadRequestException.class,()->google.complete("test-sub",email,false,"Demo"));
        users.saveAndFlush(new User("Existing",email,"encoded-password",null,UserRole.USER,AccountStatus.ACTIVE));
        assertThrows(BadRequestException.class,()->google.complete("new-sub",email,true,"Demo"));
    }
}
