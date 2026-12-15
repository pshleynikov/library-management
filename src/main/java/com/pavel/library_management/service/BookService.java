package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateBookDTO;
import com.pavel.library_management.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {

    List<Book> findAll();

    Optional<Book> findById(Long id);

    Book save(Book book);

    void deleteById(Long id);

    List<Book> findByTitleContaining(String title);

    List<Book> findByAuthorId(Long authorId);

    List<Book> findAvailableBooks();

    Optional<Book> findByIsbn(String isbn);

    List<Book> findOverdueBooks();

    // новые методы практики 3
    Book create(CreateBookDTO dto);

    Book update(Long id, CreateBookDTO dto);
}