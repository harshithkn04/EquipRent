package com.equiprent.auth;

import java.util.UUID;

import com.equiprent.auth.dto.RegisterRequest;
import com.equiprent.user.UserProfile;
import com.equiprent.user.UserProfileRepository;
import com.equiprent.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class RegistrationTransactionTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private UserProfileRepository userProfileRepository;

    @Test
    void shouldRollbackUserWhenProfileCreationFails() {

        String email = UUID.randomUUID() + "@example.test";

        RegisterRequest request = new RegisterRequest(
                "Transaction Test User",
                email,
                "Demo-rental-test-password",
                null
        );

        when(userProfileRepository.saveAndFlush(
                any(UserProfile.class)))
                .thenThrow(new IllegalStateException(
                        "Simulated profile creation failure."
                ));

        try {

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> registrationService.register(request)
            );

            assertEquals(
                    "Simulated profile creation failure.",
                    exception.getMessage()
            );

            verify(userProfileRepository)
                    .saveAndFlush(any(UserProfile.class));

            assertFalse(
                    userRepository.existsByEmail(email),
                    "User must not remain after transaction rollback."
            );

        } finally {

            // Clean up the test account if rollback ever fails
            userRepository.findByEmail(email)
                    .ifPresent(userRepository::delete);
        }
    }
}