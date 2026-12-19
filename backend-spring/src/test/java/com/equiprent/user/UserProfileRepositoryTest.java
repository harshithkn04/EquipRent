package com.equiprent.user;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserProfileRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldSaveAndFindProfileByUserId() {

        User user = createUser();

        UserProfile profile = new UserProfile(
                user,
                null,
                "Equipment rental enthusiast",
                "Bengaluru",
                "Jayanagar"
        );

        UserProfile savedProfile =
                userProfileRepository.saveAndFlush(profile);

        Long profileId = savedProfile.getId();
        Long userId = user.getId();

        assertNotNull(profileId);

        entityManager.clear();

        UserProfile foundProfile = userProfileRepository
                .findByUser_Id(userId)
                .orElseThrow();

        assertEquals(profileId, foundProfile.getId());
        assertEquals(userId, foundProfile.getUser().getId());
        assertEquals("Bengaluru", foundProfile.getCity());
        assertEquals("Jayanagar", foundProfile.getLocality());

        assertTrue(
                userProfileRepository.existsByUser_Id(userId)
        );
    }

    @Test
    void shouldReturnEmptyWhenUserHasNoProfile() {

        User user = createUser();

        assertTrue(
                userProfileRepository
                        .findByUser_Id(user.getId())
                        .isEmpty()
        );

        assertFalse(
                userProfileRepository
                        .existsByUser_Id(user.getId())
        );
    }

    private User createUser() {

        User user = new User(
                "Demo User",
                UUID.randomUUID() + "@example.test",
                null,
                null,
                UserRole.USER,
                AccountStatus.ACTIVE
        );

        return userRepository.saveAndFlush(user);
    }
}