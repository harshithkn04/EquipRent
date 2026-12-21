package com.equiprent.security;

import com.equiprent.user.AccountStatus;
import com.equiprent.user.User;
import com.equiprent.user.UserRepository;
import com.equiprent.user.UserRole;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthenticationManagerTest {

    @Autowired
    private ObjectProvider<AuthenticationManager>
            authenticationManagerProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String PASSWORD =
            "Demo-authentication-password";

    @Test
    void shouldAuthenticateUserWithCorrectPassword() {

        AuthenticationManager manager = getManager();

        User user = createUser(
                AccountStatus.ACTIVE,
                passwordEncoder.encode(PASSWORD)
        );

        Authentication authentication = manager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        user.getEmail().toUpperCase(Locale.ROOT),
                        PASSWORD
                )
        );

        assertTrue(authentication.isAuthenticated());
        assertEquals(user.getEmail(), authentication.getName());

        assertTrue(authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_USER")));

        assertNull(authentication.getCredentials());
    }

    @Test
    void shouldRejectIncorrectPassword() {

        AuthenticationManager manager = getManager();

        User user = createUser(
                AccountStatus.ACTIVE,
                passwordEncoder.encode(PASSWORD)
        );

        assertThrows(
                BadCredentialsException.class,
                () -> manager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        user.getEmail(),
                                        "Incorrect-password"
                                )
                )
        );
    }

    @Test
    void shouldRejectNonexistentUser() {

        AuthenticationManager manager = getManager();

        String email = UUID.randomUUID() + "@example.test";

        assertThrows(
                BadCredentialsException.class,
                () -> manager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        email,
                                        PASSWORD
                                )
                )
        );
    }

    @Test
    void shouldRejectSuspendedAccount() {

        AuthenticationManager manager = getManager();

        User user = createUser(
                AccountStatus.SUSPENDED,
                passwordEncoder.encode(PASSWORD)
        );

        assertThrows(
                LockedException.class,
                () -> manager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        user.getEmail(),
                                        PASSWORD
                                )
                )
        );
    }

    @Test
    void shouldRejectDeactivatedAccount() {

        AuthenticationManager manager = getManager();

        User user = createUser(
                AccountStatus.DEACTIVATED,
                passwordEncoder.encode(PASSWORD)
        );

        assertThrows(
                DisabledException.class,
                () -> manager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        user.getEmail(),
                                        PASSWORD
                                )
                )
        );
    }

    @Test
    void shouldRejectPasswordAuthenticationForOAuthOnlyAccount() {

        AuthenticationManager manager = getManager();

        User user = createUser(
                AccountStatus.ACTIVE,
                null
        );

        assertThrows(
                BadCredentialsException.class,
                () -> manager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        user.getEmail(),
                                        PASSWORD
                                )
                )
        );
    }

    private AuthenticationManager getManager() {

        AuthenticationManager manager =
                authenticationManagerProvider.getIfAvailable();

        assertNotNull(
                manager,
                "AuthenticationManager bean must be configured."
        );

        return manager;
    }

    private User createUser(
            AccountStatus status,
            String passwordHash) {

        String email = UUID.randomUUID() + "@example.test";

        User user = new User(
                "Authentication Test User",
                email,
                passwordHash,
                null,
                UserRole.USER,
                status
        );

        return userRepository.saveAndFlush(user);
    }
}