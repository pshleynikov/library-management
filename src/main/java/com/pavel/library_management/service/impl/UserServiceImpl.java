package com.pavel.library_management.service.impl;

import com.pavel.library_management.dto.CreateUserDTO;
import com.pavel.library_management.dto.UpdateUserDTO;
import com.pavel.library_management.entity.User;
import com.pavel.library_management.exception.DuplicateResourceException;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.UserRepository;
import com.pavel.library_management.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public User create(CreateUserDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException(
                    "Пользователь с email " + dto.getEmail() + " уже существует");
        }
        // роль не берётся из запроса: регистрация всегда создаёт обычного USER
        User user = new User(
                dto.getEmail(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getFirstName(),
                dto.getLastName());
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User update(Long id, UpdateUserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь с id " + id + " не найден"));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Пользователь с id " + id + " не найден");
        }
        userRepository.deleteById(id);
        userRepository.flush();
    }
}