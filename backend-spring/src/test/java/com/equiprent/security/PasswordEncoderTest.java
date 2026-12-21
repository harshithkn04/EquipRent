package com.equiprent.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PasswordEncoderTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldHashPasswordAndVerifyIt() {

        String password = "Demo-rental-test-password";

        assertInstanceOf(
                BCryptPasswordEncoder.class,
                passwordEncoder
        );

        String hash = passwordEncoder.encode(password);

        assertNotNull(hash);
        assertNotEquals(password, hash);

        assertTrue(
                passwordEncoder.matches(password, hash)
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String password = "Demo-rental-test-password";

        String firstHash = passwordEncoder.encode(password);
        String secondHash = passwordEncoder.encode(password);

        assertNotEquals(firstHash, secondHash);

        assertTrue(
                passwordEncoder.matches(password, firstHash)
        );

        assertTrue(
                passwordEncoder.matches(password, secondHash)
        );
    }

    @Test
    void shouldRejectIncorrectPassword() {

        String hash = passwordEncoder.encode(
                "Demo-rental-test-password"
        );

        assertFalse(
                passwordEncoder.matches(
                        "Incorrect-test-password",
                        hash
                )
        );
    }

    @Test
    void shouldHashPasswordAtBcryptByteLimit() {

        String password = "\u00e9".repeat(36);

        String hash = passwordEncoder.encode(password);

        assertTrue(
                passwordEncoder.matches(password, hash)
        );
    }
}