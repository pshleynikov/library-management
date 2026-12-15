package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateCategoryDTO;
import com.pavel.library_management.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    List<Category> findAll();

    Optional<Category> findById(Long id);

    Category create(CreateCategoryDTO dto);

    Category update(Long id, CreateCategoryDTO dto);

    void deleteById(Long id);
}