package com.pavel.library_management.repository;

import com.pavel.library_management.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoanRepositoryTest {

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

    private User user;
    private Book book;

    @BeforeEach
    void setUp() {
        Author author = authorRepository.save(new Author("Лев", "Толстой"));
        Category category = categoryRepository.save(new Category("Художественная литература", "Романы"));
        book = new Book("Война и мир", "978-5-17-123456-7", LocalDate.of(1869, 1, 1), 5);
        book.setAuthor(author);
        book.setCategory(category);
        book = bookRepository.save(book);
        user = userRepository.save(new User("reader@library.com", "hash", "Читатель", "Тестовый"));
    }

    private Loan saveLoan(LoanStatus status, LocalDateTime dueDate) {
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setUser(user);
        loan.setLoanDate(LocalDateTime.now().minusDays(20));
        loan.setDueDate(dueDate);
        loan.setStatus(status);
        return loanRepository.save(loan);
    }

    @Test
    void findByStatus_ShouldReturnOnlyLoansWithGivenStatus() {
        saveLoan(LoanStatus.ACTIVE, LocalDateTime.now().plusDays(5));
        saveLoan(LoanStatus.RETURNED, LocalDateTime.now().plusDays(5));

        List<Loan> result = loanRepository.findByStatus(LoanStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(LoanStatus.ACTIVE, result.get(0).getStatus());
    }

    @Test
    void findByUserId_ShouldReturnLoansOfUser() {
        saveLoan(LoanStatus.ACTIVE, LocalDateTime.now().plusDays(5));

        assertEquals(1, loanRepository.findByUserId(user.getId()).size());
        assertTrue(loanRepository.findByUserId(user.getId() + 1000).isEmpty());
    }

    @Test
    void findOverdueLoans_ShouldReturnOnlyActiveLoansPastDueDate() {
        Loan overdue = saveLoan(LoanStatus.ACTIVE, LocalDateTime.now().minusDays(3));
        saveLoan(LoanStatus.ACTIVE, LocalDateTime.now().plusDays(3));

        List<Loan> result = loanRepository.findOverdueLoans(LocalDateTime.now());

        assertEquals(1, result.size());
        assertEquals(overdue.getId(), result.get(0).getId());
    }

    @Test
    void findActiveLoanByBookAndUser_ShouldFindOnlyActiveLoan() {
        Loan loan = saveLoan(LoanStatus.ACTIVE, LocalDateTime.now().plusDays(5));

        assertTrue(loanRepository.findActiveLoanByBookAndUser(book.getId(), user.getId()).isPresent());

        loan.setStatus(LoanStatus.RETURNED);
        loanRepository.saveAndFlush(loan);

        assertTrue(loanRepository.findActiveLoanByBookAndUser(book.getId(), user.getId()).isEmpty());
    }
}