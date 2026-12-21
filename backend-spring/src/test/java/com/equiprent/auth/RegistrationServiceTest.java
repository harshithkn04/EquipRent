package com.equiprent.auth;

import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.equiprent.auth.dto.RegisterRequest;
import com.equiprent.auth.dto.RegisterResponse;
import com.equiprent.common.exception.ResourceConflictException;
import com.equiprent.user.AccountStatus;
import com.equiprent.user.User;
import com.equiprent.user.UserProfile;
import com.equiprent.user.UserProfileRepository;
import com.equiprent.user.UserRepository;
import com.equiprent.user.UserRole;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RegistrationServiceTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldRegisterUserAndCreateProfile() {

        String email = generateEmail();
        String password = "Demo-rental-test-password";

        RegisterRequest request = new RegisterRequest(
                " Demo User ",
                email.toUpperCase(Locale.ROOT),
                password,
                null
        );

        RegisterResponse response =
                registrationService.register(request);

        assertNotNull(response.userId());

        assertEquals("Demo User", response.name());
        assertEquals(email, response.email());
        assertEquals(UserRole.USER, response.role());
        assertEquals(
                AccountStatus.ACTIVE,
                response.accountStatus()
        );

        assertFalse(response.emailVerified());
        assertFalse(response.phoneVerified());

        entityManager.clear();

        User savedUser = userRepository
                .findById(response.userId())
                .orElseThrow();

        assertNotNull(savedUser.getPasswordHash());

        assertNotEquals(
                password,
                savedUser.getPasswordHash()
        );

        assertTrue(passwordEncoder.matches(
                password,
                savedUser.getPasswordHash()
        ));

        assertNull(savedUser.getPhone());

        UserProfile profile = userProfileRepository
                .findByUser_Id(savedUser.getId())
                .orElseThrow();

        assertEquals(
                savedUser.getId(),
                profile.getUser().getId()
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {

        String email = generateEmail();

        registrationService.register(
                createRequest(email, null)
        );

        RegisterRequest duplicateRequest =
                createRequest(
                        email.toUpperCase(Locale.ROOT),
                        null
                );

        assertThrows(
                ResourceConflictException.class,
                () -> registrationService.register(
                        duplicateRequest
                )
        );
    }

    @Test
    void shouldRejectDuplicatePhone() {

        String phone = "+12025550123";

        registrationService.register(
                createRequest(generateEmail(), phone)
        );

        RegisterRequest duplicateRequest = createRequest(
                generateEmail(),
                phone
        );

        assertThrows(
                ResourceConflictException.class,
                () -> registrationService.register(
                        duplicateRequest
                )
        );
    }

    private RegisterRequest createRequest(
            String email,
            String phone) {

        return new RegisterRequest(
                "Demo User",
                email,
                "Demo-rental-test-password",
                phone
        );
    }

    private String generateEmail() {

        return UUID.randomUUID() + "@example.test";
    }
}