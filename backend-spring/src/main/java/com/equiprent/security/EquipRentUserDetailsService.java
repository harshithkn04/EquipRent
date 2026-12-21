package com.equiprent.security;

import com.equiprent.user.AccountStatus;
import com.equiprent.user.User;
import com.equiprent.user.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class EquipRentUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public EquipRentUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {

        if (email == null || email.isBlank()) {
            throw invalidCredentials();
        }

        String normalizedEmail = email.strip()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(this::invalidCredentials);

        String passwordHash = user.getPasswordHash();

        if (passwordHash == null || passwordHash.isBlank()) {
            throw invalidCredentials();
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(passwordHash)
                .roles(user.getRole().name())
                .accountLocked(
                        user.getAccountStatus()
                                == AccountStatus.SUSPENDED
                )
                .disabled(
                        user.getAccountStatus()
                                == AccountStatus.DEACTIVATED
                )
                .accountExpired(false)
                .credentialsExpired(false)
                .build();
    }

    private UsernameNotFoundException invalidCredentials() {

        return new UsernameNotFoundException(
                "Invalid email or password."
        );
    }
}