package com.equiprent.security;

import com.equiprent.user.AccountStatus;
import com.equiprent.user.User;
import com.equiprent.user.UserRepository;
import com.equiprent.user.UserRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipRentUserDetailsServiceTest {

    private UserRepository userRepository;
    private EquipRentUserDetailsService userDetailsService;

    private static final String EMAIL = "demo@example.test";
    private static final String PASSWORD_HASH = "encoded-test-password";

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);

        userDetailsService =
                new EquipRentUserDetailsService(userRepository);
    }

    @Test
    void shouldLoadActiveUserByEmail() {

        User user = createUser(
                UserRole.USER,
                AccountStatus.ACTIVE,
                PASSWORD_HASH
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername(EMAIL);

        assertNotNull(details);
        assertEquals(EMAIL, details.getUsername());
        assertEquals(PASSWORD_HASH, details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isCredentialsNonExpired());

        assertTrue(details.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_USER")));

        verify(userRepository).findByEmail(EMAIL);
    }

    @Test
    void shouldNormalizeEmailBeforeSearching() {

        User user = createUser(
                UserRole.USER,
                AccountStatus.ACTIVE,
                PASSWORD_HASH
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername(
                        "  DEMO@EXAMPLE.TEST  "
                );

        assertNotNull(details);
        assertEquals(EMAIL, details.getUsername());

        verify(userRepository).findByEmail(EMAIL);
    }

    @Test
    void shouldMapAdministratorAuthority() {

        User user = createUser(
                UserRole.ADMIN,
                AccountStatus.ACTIVE,
                PASSWORD_HASH
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername(EMAIL);

        assertNotNull(details);

        assertTrue(details.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN")));
    }

    @Test
    void shouldRejectNonexistentUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(EMAIL)
        );
    }

    @Test
    void shouldMarkSuspendedAccountAsLocked() {

        User user = createUser(
                UserRole.USER,
                AccountStatus.SUSPENDED,
                PASSWORD_HASH
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername(EMAIL);

        assertNotNull(details);
        assertFalse(details.isAccountNonLocked());
    }

    @Test
    void shouldMarkDeactivatedAccountAsDisabled() {

        User user = createUser(
                UserRole.USER,
                AccountStatus.DEACTIVATED,
                PASSWORD_HASH
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername(EMAIL);

        assertNotNull(details);
        assertFalse(details.isEnabled());
    }

    @Test
    void shouldRejectPasswordLoginForOAuthOnlyUser() {

        User user = createUser(
                UserRole.USER,
                AccountStatus.ACTIVE,
                null
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(EMAIL)
        );
    }

    private User createUser(
            UserRole role,
            AccountStatus accountStatus,
            String passwordHash) {

        return new User(
                "Demo User",
                EMAIL,
                passwordHash,
                null,
                role,
                accountStatus
        );
    }
}