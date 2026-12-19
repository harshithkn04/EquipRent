package com.equiprent.user;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserProfileEntityTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldPersistAndRetrieveUserProfile() {

        User user = createUser();

        entityManager.persist(user);
        entityManager.flush();

        Long userId = user.getId();

        UserProfile profile = new UserProfile(
                user,
                "https://example.test/profile.png",
                "Equipment rental enthusiast",
                "Bengaluru",
                "Jayanagar"
        );

        entityManager.persist(profile);
        entityManager.flush();

        Long profileId = profile.getId();

        assertNotNull(profileId);

        entityManager.clear();

        UserProfile savedProfile = entityManager.find(
                UserProfile.class,
                profileId
        );

        assertNotNull(savedProfile);

        assertEquals(userId, savedProfile.getUser().getId());

        assertEquals(
                user.getEmail(),
                savedProfile.getUser().getEmail()
        );

        assertEquals(
                "https://example.test/profile.png",
                savedProfile.getProfileImageUrl()
        );

        assertEquals(
                "Equipment rental enthusiast",
                savedProfile.getBio()
        );

        assertEquals("Bengaluru", savedProfile.getCity());
        assertEquals("Jayanagar", savedProfile.getLocality());

        assertNotNull(savedProfile.getCreatedAt());
        assertNotNull(savedProfile.getUpdatedAt());
    }

    @Test
    void shouldRejectDuplicateProfileForSameUser() {

        User user = createUser();

        entityManager.persist(user);

        UserProfile profile = new UserProfile(
                user,
                null,
                null,
                null,
                null
        );

        entityManager.persist(profile);
        entityManager.flush();

        assertThrows(
                DataIntegrityViolationException.class,
                () -> jdbcTemplate.update(
                        "INSERT INTO user_profiles (user_id) VALUES (?)",
                        user.getId()
                )
        );
    }

    @Test
    void shouldRejectProfileForNonexistentUser() {

        Long nonexistentUserId = Long.MAX_VALUE;

        assertNull(entityManager.find(
                User.class,
                nonexistentUserId
        ));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> jdbcTemplate.update(
                        "INSERT INTO user_profiles (user_id) VALUES (?)",
                        nonexistentUserId
                )
        );
    }

    private User createUser() {

        return new User(
                "Demo User",
                UUID.randomUUID() + "@example.test",
                null,
                null,
                UserRole.USER,
                AccountStatus.ACTIVE
        );
    }
}