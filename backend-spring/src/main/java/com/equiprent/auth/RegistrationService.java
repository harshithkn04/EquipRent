package com.equiprent.auth;

import java.sql.SQLException;
import java.util.Locale;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.equiprent.auth.dto.RegisterRequest;
import com.equiprent.auth.dto.RegisterResponse;
import com.equiprent.common.exception.ResourceConflictException;
import com.equiprent.user.AccountStatus;
import com.equiprent.user.User;
import com.equiprent.user.UserProfile;
import com.equiprent.user.UserProfileRepository;
import com.equiprent.user.UserRepository;
import com.equiprent.user.UserRole;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class RegistrationService {

    private final UserRepository userRepository;

    private final UserProfileRepository userProfileRepository;

    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(
            @NotNull @Valid RegisterRequest request) {

        // Normalize registration details
        String name = request.name().strip();

        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        String phone = request.phone();

        // Prevent duplicate email registration
        if (userRepository.existsByEmail(email)) {

            throw new ResourceConflictException(
                    "An account with these contact details already exists."
            );
        }

        // Prevent duplicate phone registration
        if (phone != null
                && userRepository.existsByPhone(phone)) {

            throw new ResourceConflictException(
                    "An account with these contact details already exists."
            );
        }

        // Hash the password using BCrypt
        String passwordHash = passwordEncoder.encode(
                request.password()
        );

        // Create the user account
        User user = new User(
                name,
                email,
                passwordHash,
                phone,
                UserRole.USER,
                AccountStatus.ACTIVE
        );

        User savedUser;

        try {

            savedUser = userRepository.saveAndFlush(user);

        } catch (DataIntegrityViolationException ex) {

            // Handle concurrent duplicate registrations
            if (ex.getMostSpecificCause()
                    instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1062) {

                throw new ResourceConflictException(
                        "An account with these contact details already exists."
                );
            }

            throw ex;
        }

        // Create the associated user profile
        UserProfile profile = new UserProfile(
                savedUser,
                null,
                null,
                null,
                null
        );

        userProfileRepository.saveAndFlush(profile);

        // Return safe account information
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getAccountStatus(),
                savedUser.isEmailVerified(),
                savedUser.isPhoneVerified()
        );
    }
}