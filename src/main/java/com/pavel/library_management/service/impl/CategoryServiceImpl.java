package com.pavel.library_management.service.impl;

import com.pavel.library_management.dto.CreateCategoryDTO;
import com.pavel.library_management.entity.Category;
import com.pavel.library_management.exception.DuplicateResourceException;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.CategoryRepository;
import com.pavel.library_management.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    @Transactional
    public Category create(CreateCategoryDTO dto) {
        if (categoryRepository.existsByName(dto.getName())) {
            throw new DuplicateResourceException("Категория «" + dto.getName() + "» уже существует");
        }
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category update(Long id, CreateCategoryDTO dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Категория с id " + id + " не найдена"));

        categoryRepository.findByName(dto.getName())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Категория «" + dto.getName() + "» уже существует");
                });

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Категория с id " + id + " не найдена");
        }
        categoryRepository.deleteById(id);
        categoryRepository.flush(); // если в категории есть книги, ошибка (409) возникнет здесь
    }
}