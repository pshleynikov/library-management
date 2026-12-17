package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateLoanDTO;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.entity.Loan;
import com.pavel.library_management.entity.LoanStatus;
import com.pavel.library_management.entity.User;
import com.pavel.library_management.exception.BusinessRuleException;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.BookRepository;
import com.pavel.library_management.repository.LoanRepository;
import com.pavel.library_management.repository.UserRepository;
import com.pavel.library_management.service.impl.LoanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private User testUser;
    private Book testBook;

    @BeforeEach
    void setUp() {
        testUser = new User("reader@library.com", "hash", "Читатель", "Тестовый");
        testUser.setId(1L);

        testBook = new Book("Война и мир", "978-5-17-123456-7",
                LocalDate.of(1869, 1, 1), 3);
        testBook.setId(1L);
    }

    private CreateLoanDTO buildDto(Integer loanDays) {
        CreateLoanDTO dto = new CreateLoanDTO();
        dto.setUserId(1L);
        dto.setBookId(1L);
        dto.setLoanDays(loanDays);
        return dto;
    }

    @Test
    void borrow_ShouldDecreaseCopiesAndCreateActiveLoanForDefaultPeriod() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.findActiveLoanByBookAndUser(1L, 1L)).thenReturn(Optional.empty());
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan result = loanService.borrow(buildDto(null));

        assertEquals(2, testBook.getAvailableCopies());
        assertEquals(LoanStatus.ACTIVE, result.getStatus());
        assertSame(testBook, result.getBook());
        assertSame(testUser, result.getUser());
        assertEquals(14, ChronoUnit.DAYS.between(result.getLoanDate(), result.getDueDate()));
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void borrow_WithCustomLoanDays_ShouldUseGivenPeriod() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.findActiveLoanByBookAndUser(1L, 1L)).thenReturn(Optional.empty());
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan result = loanService.borrow(buildDto(30));

        assertEquals(30, ChronoUnit.DAYS.between(result.getLoanDate(), result.getDueDate()));
    }

    @Test
    void borrow_WhenNoCopiesLeft_ShouldThrowBusinessRule() {
        testBook.setAvailableCopies(0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        assertThrows(BusinessRuleException.class, () -> loanService.borrow(buildDto(null)));

        assertEquals(0, testBook.getAvailableCopies());
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrow_WhenSameBookAlreadyBorrowed_ShouldThrowBusinessRule() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.findActiveLoanByBookAndUser(1L, 1L)).thenReturn(Optional.of(new Loan()));

        assertThrows(BusinessRuleException.class, () -> loanService.borrow(buildDto(null)));

        assertEquals(3, testBook.getAvailableCopies());
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrow_WhenUserNotFound_ShouldThrowNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.borrow(buildDto(null)));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrow_WhenBookNotFound_ShouldThrowNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.borrow(buildDto(null)));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void returnBook_ShouldMarkReturnedAndIncreaseCopies() {
        testBook.setAvailableCopies(2);
        Loan loan = new Loan();
        loan.setId(10L);
        loan.setBook(testBook);
        loan.setUser(testUser);
        loan.setStatus(LoanStatus.ACTIVE);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan result = loanService.returnBook(10L);

        assertEquals(LoanStatus.RETURNED, result.getStatus());
        assertNotNull(result.getReturnDate());
        assertEquals(3, testBook.getAvailableCopies());
    }

    @Test
    void returnBook_WhenAlreadyReturned_ShouldThrowBusinessRule() {
        Loan loan = new Loan();
        loan.setId(10L);
        loan.setBook(testBook);
        loan.setStatus(LoanStatus.RETURNED);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        assertThrows(BusinessRuleException.class, () -> loanService.returnBook(10L));

        assertEquals(3, testBook.getAvailableCopies());
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void returnBook_WhenLoanNotFound_ShouldThrowNotFound() {
        when(loanRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.returnBook(999L));
    }

    @Test
    void findByUserId_WhenUserExists_ShouldReturnLoans() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(loanRepository.findByUserId(1L)).thenReturn(List.of(new Loan()));

        assertEquals(1, loanService.findByUserId(1L).size());
    }

    @Test
    void findByUserId_WhenUserNotFound_ShouldThrowNotFound() {
        when(userRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> loanService.findByUserId(999L));

        verify(loanRepository, never()).findByUserId(anyLong());
    }

    @Test
    void findOverdue_ShouldQueryRepositoryWithCurrentTime() {
        when(loanRepository.findOverdueLoans(any(LocalDateTime.class))).thenReturn(List.of(new Loan()));

        assertEquals(1, loanService.findOverdue().size());
        verify(loanRepository).findOverdueLoans(any(LocalDateTime.class));
    }
}