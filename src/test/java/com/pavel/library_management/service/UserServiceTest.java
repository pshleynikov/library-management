package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateUserDTO;
import com.pavel.library_management.dto.UpdateUserDTO;
import com.pavel.library_management.entity.Role;
import com.pavel.library_management.entity.User;
import com.pavel.library_management.exception.DuplicateResourceException;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.UserRepository;
import com.pavel.library_management.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("test@library.com", "$2a$10$hash", "Тест", "Пользователь");
        testUser.setId(1L);
    }

    private CreateUserDTO buildCreateDto() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setEmail("new@library.com");
        dto.setPassword("password123");
        dto.setFirstName("Новый");
        dto.setLastName("Пользователь");
        return dto;
    }

    @Test
    void create_ShouldEncodePasswordAndAssignUserRole() {
        CreateUserDTO dto = buildCreateDto();
        when(userRepository.existsByEmail("new@library.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.create(dto);

        assertEquals("new@library.com", result.getEmail());
        assertEquals("$2a$10$encoded", result.getPassword());
        assertEquals(Role.USER, result.getRole());
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void create_WithExistingEmail_ShouldThrowDuplicate() {
        CreateUserDTO dto = buildCreateDto();
        when(userRepository.existsByEmail("new@library.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.create(dto));

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void update_ShouldChangeNamesAndKeepPassword() {
        UpdateUserDTO dto = new UpdateUserDTO();
        dto.setFirstName("Иван");
        dto.setLastName("Петров");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.update(1L, dto);

        assertEquals("Иван", result.getFirstName());
        assertEquals("Петров", result.getLastName());
        assertEquals("$2a$10$hash", result.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void update_WhenUserNotFound_ShouldThrowNotFound() {
        UpdateUserDTO dto = new UpdateUserDTO();
        dto.setFirstName("Иван");
        dto.setLastName("Петров");
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.update(999L, dto));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void findAll_ShouldReturnAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        assertEquals(1, userService.findAll().size());
    }

    @Test
    void findByEmail_WhenUserExists_ShouldReturnUser() {
        when(userRepository.findByEmail("test@library.com")).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByEmail("test@library.com");

        assertTrue(result.isPresent());
        assertEquals("test@library.com", result.get().getEmail());
    }

    @Test
    void findByEmail_WhenUserNotExists_ShouldReturnEmpty() {
        when(userRepository.findByEmail("none@library.com")).thenReturn(Optional.empty());

        assertFalse(userService.findByEmail("none@library.com").isPresent());
    }

    @Test
    void deleteById_WhenUserExists_ShouldDeleteAndFlush() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteById(1L);

        verify(userRepository).deleteById(1L);
        verify(userRepository).flush();
    }

    @Test
    void deleteById_WhenUserNotExists_ShouldThrowNotFound() {
        when(userRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteById(999L));

        verify(userRepository, never()).deleteById(anyLong());
    }
}