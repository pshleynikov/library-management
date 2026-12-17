package com.pavel.library_management.controller;

import com.pavel.library_management.entity.*;
import com.pavel.library_management.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LoanControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User reader;
    private Book book;

    @BeforeEach
    void setUp() {
        Author author = authorRepository.save(new Author("Лев", "Толстой"));
        Category category = categoryRepository.save(new Category("Художественная литература", "Романы"));
        book = new Book("Война и мир", "978-5-17-123456-7", LocalDate.of(1869, 1, 1), 1);
        book.setAuthor(author);
        book.setCategory(category);
        book = bookRepository.save(book);
        reader = userRepository.save(new User("reader@library.com", "hash", "Читатель", "Тестовый"));
    }

    private String loanJson(Long userId, Long bookId) {
        return "{\"userId\":" + userId + ",\"bookId\":" + bookId + "}";
    }

    private Loan saveActiveLoan() {
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setUser(reader);
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(14));
        loan.setStatus(LoanStatus.ACTIVE);
        return loanRepository.save(loan);
    }

    @Test
    void getLoans_WithoutLogin_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getLoans_AsUser_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/loans").with(asUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void borrow_AsUser_ShouldReturn201AndDecreaseCopies() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .with(asUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanJson(reader.getId(), book.getId())))
                .andExpect(status().isCreated());

        assertEquals(0, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void borrow_WhenNoCopiesLeft_ShouldReturn409() throws Exception {
        book.setAvailableCopies(0);
        bookRepository.save(book);

        mockMvc.perform(post("/api/loans")
                        .with(asUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanJson(reader.getId(), book.getId())))
                .andExpect(status().isConflict());
    }

    @Test
    void borrow_WhenUserNotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .with(asUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanJson(999999L, book.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnBook_ShouldReturn200AndIncreaseCopies() throws Exception {
        Loan loan = saveActiveLoan();

        mockMvc.perform(post("/api/loans/{id}/return", loan.getId()).with(asUser()))
                .andExpect(status().isOk());

        assertEquals(2, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void returnBook_Twice_ShouldReturn409() throws Exception {
        Loan loan = saveActiveLoan();

        mockMvc.perform(post("/api/loans/{id}/return", loan.getId()).with(asUser()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/loans/{id}/return", loan.getId()).with(asUser()))
                .andExpect(status().isConflict());
    }

    @Test
    void getLoanById_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/loans/999999").with(asUser()))
                .andExpect(status().isNotFound());
    }
}