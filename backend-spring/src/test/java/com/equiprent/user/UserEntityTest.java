package com.equiprent.user;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserEntityTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldPersistAndRetrieveUser() {

        String email = UUID.randomUUID() + "@example.test";

        User user = new User(
                "Demo User",
                email,
                null,
                null,
                UserRole.USER,
                AccountStatus.ACTIVE
        );

        entityManager.persist(user);
        entityManager.flush();

        assertNotNull(user.getId());

        Long userId = user.getId();

        entityManager.clear();

        User savedUser = entityManager.find(
                User.class,
                userId
        );

        assertNotNull(savedUser);
        assertEquals("Demo User", savedUser.getName());
        assertEquals(email, savedUser.getEmail());
        assertEquals(UserRole.USER, savedUser.getRole());
        assertEquals(AccountStatus.ACTIVE,
                savedUser.getAccountStatus());

        assertNull(savedUser.getPhone());
        assertNull(savedUser.getPasswordHash());

        assertFalse(savedUser.isEmailVerified());
        assertFalse(savedUser.isPhoneVerified());

        assertNotNull(savedUser.getCreatedAt());
        assertNotNull(savedUser.getUpdatedAt());
    }
}