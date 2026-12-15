package com.pavel.library_management.service;

import com.pavel.library_management.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<User> findAll();

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    User save(User user);

    void deleteById(Long id);

    // новый метод практики 2
    boolean existsByEmail(String email);
}