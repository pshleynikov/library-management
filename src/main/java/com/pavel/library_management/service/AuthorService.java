package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateAuthorDTO;
import com.pavel.library_management.entity.Author;

import java.util.List;
import java.util.Optional;

public interface AuthorService {

    List<Author> findAll();

    Optional<Author> findById(Long id);

    List<Author> search(String name);

    Author create(CreateAuthorDTO dto);

    Author update(Long id, CreateAuthorDTO dto);

    void deleteById(Long id);
}