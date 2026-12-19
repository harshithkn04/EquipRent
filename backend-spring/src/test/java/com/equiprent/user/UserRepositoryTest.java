package com.equiprent.user;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldSaveAndFindUserById() {

        User user = createUser(generateEmail(), null);

        User savedUser = userRepository.saveAndFlush(user);

        assertNotNull(savedUser.getId());

        Long userId = savedUser.getId();

        entityManager.clear();

        User retrievedUser = userRepository.findById(userId)
                .orElseThrow();

        assertEquals(userId, retrievedUser.getId());
        assertEquals(user.getEmail(), retrievedUser.getEmail());
    }

    @Test
    void shouldFindUserByEmailAndCheckExistence() {

        String email = generateEmail();

        userRepository.saveAndFlush(createUser(email, null));

        User foundUser = userRepository.findByEmail(email)
                .orElseThrow();

        assertEquals(email, foundUser.getEmail());
        assertTrue(userRepository.existsByEmail(email));

        String missingEmail = generateEmail();

        assertTrue(userRepository.findByEmail(missingEmail).isEmpty());
        assertFalse(userRepository.existsByEmail(missingEmail));
    }

    @Test
    void shouldFindUserByPhoneAndCheckExistence() {

        String phone = "+12025550123";
        String email = generateEmail();

        userRepository.saveAndFlush(createUser(email, phone));

        User foundUser = userRepository.findByPhone(phone)
                .orElseThrow();

        assertEquals(phone, foundUser.getPhone());
        assertEquals(email, foundUser.getEmail());

        assertTrue(userRepository.existsByPhone(phone));
        assertFalse(userRepository.existsByPhone("+12025550124"));
    }

    @Test
    void shouldRejectDuplicateEmail() {

        String email = generateEmail();

        userRepository.saveAndFlush(createUser(email, null));

        User duplicateUser = createUser(email, null);

        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(duplicateUser)
        );
    }

    private User createUser(String email, String phone) {

        return new User(
                "Demo User",
                email,
                null,
                phone,
                UserRole.USER,
                AccountStatus.ACTIVE
        );
    }

    private String generateEmail() {

        return UUID.randomUUID() + "@example.test";
    }
}