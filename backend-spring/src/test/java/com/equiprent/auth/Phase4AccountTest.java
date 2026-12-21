package com.equiprent.auth;

import com.equiprent.user.User;
import com.equiprent.user.UserRole;
import com.equiprent.user.AccountStatus;
import com.equiprent.user.UserRepository;
import com.equiprent.user.UserProfileRepository;
import com.equiprent.user.UserProfile;
import com.equiprent.user.ProfileService;
import com.equiprent.user.ProfileUpdateRequest;
import com.equiprent.common.exception.BadRequestException;
import com.equiprent.common.exception.UnauthorizedException;
import com.equiprent.auth.dto.LoginRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.ArgumentCaptor;

@SpringBootTest @ActiveProfiles("test") @Transactional
class Phase4AccountTest {
    @Autowired UserRepository users;
    @Autowired UserProfileRepository profiles;
    @Autowired PasswordEncoder encoder;
    @Autowired ProfileService profile;
    @Autowired ChallengeService challenges;
    @Autowired LoginService login;
    @Autowired SessionService sessions;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
    @MockitoBean VerificationDelivery delivery;
    static final String PASSWORD="Test-only-password-123";
    static final String NEW_PASSWORD="New-test-only-password-456";
    private User user() {
        User user=users.saveAndFlush(new User("Demo", UUID.randomUUID()+"@example.test",
                encoder.encode(PASSWORD),null,UserRole.USER,AccountStatus.ACTIVE));
        profiles.saveAndFlush(new UserProfile(user,null,null,null,null));
        return user;
    }
    @Test void privateAndPublicProfilesSeparateContactData() {
        User user=user();
        var response=profile.update(user.getId(),new ProfileUpdateRequest("Updated",null,"Bio","Bengaluru",""));
        assertEquals("Updated",response.name());
        assertEquals("Bengaluru",profile.publicProfile(user.getId()).city());
        assertEquals(user.getEmail(),profile.me(user.getId()).email());
    }
    @Test void emailChallengeIsSingleUse() {
        User user=user();
        challenges.sendEmail(user.getId());
        ArgumentCaptor<String> raw=ArgumentCaptor.forClass(String.class);
        verify(delivery).deliver(eq("EMAIL_VERIFY"),eq(user.getEmail()),raw.capture());
        challenges.verifyEmail(raw.getValue());
        assertTrue(users.findById(user.getId()).orElseThrow().isEmailVerified());
        assertThrows(BadRequestException.class,()->challenges.verifyEmail(raw.getValue()));
    }
    @Test void phoneChallengeIsBoundToCurrentPhone() {
        User user=user();
        String phone="+919"+String.format("%09d",new java.security.SecureRandom().nextInt(1_000_000_000));
        profile.update(user.getId(),new ProfileUpdateRequest(null,phone,null,null,null));
        challenges.sendPhone(user.getId());
        ArgumentCaptor<String> raw=ArgumentCaptor.forClass(String.class);
        verify(delivery).deliver(eq("PHONE_VERIFY"),eq(phone),raw.capture());
        challenges.verifyPhone(user.getId(),raw.getValue());
        assertTrue(users.findById(user.getId()).orElseThrow().isPhoneVerified());
        profile.update(user.getId(),new ProfileUpdateRequest(null,"",null,null,null));
        assertFalse(users.findById(user.getId()).orElseThrow().isPhoneVerified());
    }
    @Test void otpStopsAfterFiveIncorrectAttempts() {
        User user=user();
        String phone="+919"+String.format("%09d",new java.security.SecureRandom().nextInt(1_000_000_000));
        profile.update(user.getId(),new ProfileUpdateRequest(null,phone,null,null,null));
        challenges.sendPhone(user.getId());
        ArgumentCaptor<String> raw=ArgumentCaptor.forClass(String.class);
        verify(delivery).deliver(eq("PHONE_VERIFY"),eq(phone),raw.capture());
        String wrong=raw.getValue().equals("000000")?"111111":"000000";
        for(int i=0;i<5;i++) assertThrows(BadRequestException.class,()->challenges.verifyPhone(user.getId(),wrong));
        assertThrows(BadRequestException.class,()->challenges.verifyPhone(user.getId(),raw.getValue()));
        assertFalse(user.isPhoneVerified());
        assertEquals(5,jdbc.queryForObject("SELECT attempt_count FROM verification_tokens WHERE user_id=? AND purpose='PHONE_VERIFY'",Integer.class,user.getId()));
    }
    @Test void changePasswordRevokesOtherSessions() {
        User user=user();
        var session=login.login(new LoginRequest(user.getEmail(),PASSWORD));
        challenges.changePassword(user.getId(),PASSWORD,NEW_PASSWORD);
        assertTrue(encoder.matches(NEW_PASSWORD,user.getPasswordHash()));
        assertEquals(0L,jdbc.queryForObject("SELECT COUNT(*) FROM auth_sessions WHERE user_id=? AND revoked_at IS NULL",Long.class,user.getId()));
        assertThrows(UnauthorizedException.class,()->sessions.refresh(session.refreshToken()));
    }
    @Test void forgotPasswordForUnverifiedAccountDoesNotDeliver() {
        User user=user();
        challenges.forgotPassword(user.getEmail());
        verifyNoInteractions(delivery);
    }
    @Test void resetRevokesSessionsAndReplacesHash() {
        User user=user();
        user.verifyEmail(); users.saveAndFlush(user);
        login.login(new LoginRequest(user.getEmail(),PASSWORD));
        challenges.forgotPassword(user.getEmail());
        ArgumentCaptor<String> raw=ArgumentCaptor.forClass(String.class);
        verify(delivery).deliver(eq("PASSWORD_RESET"),eq(user.getEmail()),raw.capture());
        challenges.resetPassword(raw.getValue(),NEW_PASSWORD);
        assertTrue(encoder.matches(NEW_PASSWORD,user.getPasswordHash()));
        assertEquals(0L,jdbc.queryForObject("SELECT COUNT(*) FROM auth_sessions WHERE user_id=? AND revoked_at IS NULL",Long.class,user.getId()));
        // Old password is rejected by the actual authentication provider.
        assertThrows(UnauthorizedException.class,()->login.login(new LoginRequest(user.getEmail(),PASSWORD)));
    }
}
