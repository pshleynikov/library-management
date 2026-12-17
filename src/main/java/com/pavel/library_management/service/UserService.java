package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateUserDTO;
import com.pavel.library_management.dto.UpdateUserDTO;
import com.pavel.library_management.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<User> findAll();

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    User create(CreateUserDTO dto);

    User update(Long id, UpdateUserDTO dto);

    void deleteById(Long id);
}