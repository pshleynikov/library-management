package com.pavel.library_management.repository;

import com.pavel.library_management.entity.Role;
import com.pavel.library_management.entity.User;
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

    @Test
    void findByEmail_WhenExists_ShouldReturnUser() {
        userRepository.save(new User("test@library.com", "hash", "Тест", "Пользователь"));

        User found = userRepository.findByEmail("test@library.com").orElseThrow();

        assertEquals("Тест", found.getFirstName());
    }

    @Test
    void findByEmail_WhenNotExists_ShouldReturnEmpty() {
        assertTrue(userRepository.findByEmail("none@library.com").isEmpty());
    }

    @Test
    void existsByEmail_ShouldReflectPresence() {
        userRepository.save(new User("test@library.com", "hash", "Тест", "Пользователь"));

        assertTrue(userRepository.existsByEmail("test@library.com"));
        assertFalse(userRepository.existsByEmail("none@library.com"));
    }

    @Test
    void save_ShouldAssignDefaultRoleUserAndCreatedAt() {
        User saved = userRepository.saveAndFlush(
                new User("test@library.com", "hash", "Тест", "Пользователь"));

        assertEquals(Role.USER, saved.getRole());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void save_WithDuplicateEmail_ShouldThrowIntegrityViolation() {
        userRepository.save(new User("test@library.com", "hash", "Первый", "Пользователь"));

        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(
                new User("test@library.com", "hash", "Второй", "Пользователь")));
    }
}
