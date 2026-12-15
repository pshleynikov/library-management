package com.pavel.library_management.service.impl;

import com.pavel.library_management.dto.CreateBookDTO;
import com.pavel.library_management.entity.Author;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.entity.Category;
import com.pavel.library_management.exception.DuplicateResourceException;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.AuthorRepository;
import com.pavel.library_management.repository.BookRepository;
import com.pavel.library_management.repository.CategoryRepository;
import com.pavel.library_management.service.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    public BookServiceImpl(BookRepository bookRepository,
                           AuthorRepository authorRepository,
                           CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    @Transactional
    public Book save(Book book) {
        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Книга с id " + id + " не найдена");
        }
        bookRepository.deleteById(id);
    }

    @Override
    public List<Book> findByTitleContaining(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    @Override
    public List<Book> findByAuthorId(Long authorId) {
        return bookRepository.findByAuthorId(authorId);
    }

    @Override
    public List<Book> findAvailableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    @Override
    public List<Book> findOverdueBooks() {
        return bookRepository.findOverdueBooks();
    }

    @Override
    @Transactional
    public Book create(CreateBookDTO dto) {
        if (bookRepository.findByIsbn(dto.getIsbn()).isPresent()) {
            throw new DuplicateResourceException("Книга с ISBN " + dto.getIsbn() + " уже существует");
        }
        Book book = new Book();
        applyDto(book, dto);
        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public Book update(Long id, CreateBookDTO dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга с id " + id + " не найдена"));

        bookRepository.findByIsbn(dto.getIsbn())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Книга с ISBN " + dto.getIsbn() + " уже существует");
                });

        applyDto(book, dto);
        return bookRepository.save(book);
    }

    private void applyDto(Book book, CreateBookDTO dto) {
        Author author = authorRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Автор с id " + dto.getAuthorId() + " не найден"));
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Категория с id " + dto.getCategoryId() + " не найдена"));

        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setPublicationDate(dto.getPublicationDate());
        book.setAvailableCopies(dto.getAvailableCopies());
        book.setAuthor(author);
        book.setCategory(category);
    }
}