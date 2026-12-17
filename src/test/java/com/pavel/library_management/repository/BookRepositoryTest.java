package com.pavel.library_management.repository;

import com.pavel.library_management.entity.Author;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.entity.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Author author;
    private Category category;

    @BeforeEach
    void setUp() {
        author = authorRepository.save(new Author("Лев", "Толстой"));
        category = categoryRepository.save(new Category("Художественная литература", "Романы"));
    }

    private Book saveBook(String title, String isbn, int copies) {
        Book book = new Book(title, isbn, LocalDate.of(1869, 1, 1), copies);
        book.setAuthor(author);
        book.setCategory(category);
        return bookRepository.save(book);
    }

    @Test
    void findByIsbn_WhenExists_ShouldReturnBook() {
        saveBook("Война и мир", "978-5-17-123456-7", 5);

        assertTrue(bookRepository.findByIsbn("978-5-17-123456-7").isPresent());
    }

    @Test
    void findByIsbn_WhenNotExists_ShouldReturnEmpty() {
        assertTrue(bookRepository.findByIsbn("000").isEmpty());
    }

    @Test
    void findByTitleContainingIgnoreCase_ShouldIgnoreCase() {
        saveBook("Война и мир", "978-5-17-123456-7", 5);
        saveBook("Анна Каренина", "978-5-17-123457-4", 2);

        List<Book> result = bookRepository.findByTitleContainingIgnoreCase("ВОЙНА");

        assertEquals(1, result.size());
        assertEquals("Война и мир", result.get(0).getTitle());
    }

    @Test
    void findByAuthorId_ShouldReturnOnlyBooksOfAuthor() {
        saveBook("Война и мир", "978-5-17-123456-7", 5);
        Author other = authorRepository.save(new Author("Александр", "Пушкин"));
        Book foreign = new Book("Евгений Онегин", "978-5-17-123458-1", LocalDate.of(1833, 1, 1), 3);
        foreign.setAuthor(other);
        foreign.setCategory(category);
        bookRepository.save(foreign);

        List<Book> result = bookRepository.findByAuthorId(author.getId());

        assertEquals(1, result.size());
        assertEquals("Война и мир", result.get(0).getTitle());
    }

    @Test
    void findByAvailableCopiesGreaterThan_ShouldSkipBooksWithoutCopies() {
        saveBook("Есть в наличии", "978-5-17-000000-1", 2);
        saveBook("Нет в наличии", "978-5-17-000000-2", 0);

        List<Book> result = bookRepository.findByAvailableCopiesGreaterThan(0);

        assertEquals(1, result.size());
        assertEquals("Есть в наличии", result.get(0).getTitle());
    }

    @Test
    void save_WithDuplicateIsbn_ShouldThrowIntegrityViolation() {
        saveBook("Первая", "978-5-17-123456-7", 1);
        Book duplicate = new Book("Вторая", "978-5-17-123456-7", LocalDate.of(2000, 1, 1), 1);
        duplicate.setAuthor(author);
        duplicate.setCategory(category);

        assertThrows(DataIntegrityViolationException.class,
                () -> bookRepository.saveAndFlush(duplicate));
    }
}