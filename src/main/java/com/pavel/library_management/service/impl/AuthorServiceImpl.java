package com.pavel.library_management.service.impl;

import com.pavel.library_management.dto.CreateAuthorDTO;
import com.pavel.library_management.entity.Author;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.AuthorRepository;
import com.pavel.library_management.service.AuthorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorServiceImpl(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Override
    public List<Author> findAll() {
        return authorRepository.findAll();
    }

    @Override
    public Optional<Author> findById(Long id) {
        return authorRepository.findById(id);
    }

    @Override
    public List<Author> search(String name) {
        return authorRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
    }

    @Override
    @Transactional
    public Author create(CreateAuthorDTO dto) {
        Author author = new Author();
        applyDto(author, dto);
        return authorRepository.save(author);
    }

    @Override
    @Transactional
    public Author update(Long id, CreateAuthorDTO dto) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автор с id " + id + " не найден"));
        applyDto(author, dto);
        return authorRepository.save(author);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!authorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Автор с id " + id + " не найден");
        }
        authorRepository.deleteById(id);
        authorRepository.flush(); // если у автора есть книги, ошибка (409) возникнет здесь
    }

    private void applyDto(Author author, CreateAuthorDTO dto) {
        author.setFirstName(dto.getFirstName());
        author.setLastName(dto.getLastName());
        author.setBirthDate(dto.getBirthDate());
        author.setBiography(dto.getBiography());
    }
}