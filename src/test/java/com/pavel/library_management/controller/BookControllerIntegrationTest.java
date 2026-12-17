package com.pavel.library_management.controller;

import com.pavel.library_management.entity.Author;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.entity.Category;
import com.pavel.library_management.repository.AuthorRepository;
import com.pavel.library_management.repository.BookRepository;
import com.pavel.library_management.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BookControllerIntegrationTest extends AbstractIntegrationTest {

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

    private Book saveBook(String title, String isbn) {
        Book book = new Book(title, isbn, LocalDate.of(1869, 1, 1), 5);
        book.setAuthor(author);
        book.setCategory(category);
        return bookRepository.save(book);
    }

    private String bookJson(String title, String isbn) {
        return """
                {
                  "title": "%s",
                  "isbn": "%s",
                  "publicationDate": "1869-01-01",
                  "availableCopies": 5,
                  "authorId": %d,
                  "categoryId": %d
                }
                """.formatted(title, isbn, author.getId(), category.getId());
    }

    @Test
    void getAllBooks_WithoutLogin_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAllBooks_AsUser_ShouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/books").with(asUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getBookById_WhenExists_ShouldReturnBook() throws Exception {
        Book book = saveBook("Война и мир", "978-5-17-123456-7");

        mockMvc.perform(get("/api/books/{id}", book.getId()).with(asUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(book.getId()))
                .andExpect(jsonPath("$.title").value("Война и мир"))
                .andExpect(jsonPath("$.authorName").value("Лев Толстой"));
    }

    @Test
    void getBookById_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/books/999999").with(asUser()))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchBooks_ShouldReturnMatchingBooks() throws Exception {
        saveBook("Война и мир", "978-5-17-123456-7");
        saveBook("Анна Каренина", "978-5-17-123457-4");

        mockMvc.perform(get("/api/books/search").param("title", "война").with(asUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Война и мир"));
    }

    @Test
    void createBook_AsAdmin_ShouldReturn201() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("Война и мир", "978-5-17-123456-7")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Война и мир"))
                .andExpect(jsonPath("$.isbn").value("978-5-17-123456-7"));
    }

    @Test
    void createBook_AsUser_ShouldReturn403() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(asUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("Война и мир", "978-5-17-123456-7")))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBook_WithoutLogin_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("Война и мир", "978-5-17-123456-7")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createBook_WithDuplicateIsbn_ShouldReturn409() throws Exception {
        saveBook("Война и мир", "978-5-17-123456-7");

        mockMvc.perform(post("/api/books")
                        .with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("Другая книга", "978-5-17-123456-7")))
                .andExpect(status().isConflict());
    }

    @Test
    void createBook_WithBlankTitle_ShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("", "978-5-17-123456-7")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteBook_AsAdmin_ShouldReturn204() throws Exception {
        Book book = saveBook("Война и мир", "978-5-17-123456-7");

        mockMvc.perform(delete("/api/books/{id}", book.getId()).with(asAdmin()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteBook_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(delete("/api/books/999999").with(asAdmin()))
                .andExpect(status().isNotFound());
    }
}
