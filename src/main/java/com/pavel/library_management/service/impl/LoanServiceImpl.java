package com.pavel.library_management.service.impl;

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
import com.pavel.library_management.service.LoanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class LoanServiceImpl implements LoanService {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public LoanServiceImpl(LoanRepository loanRepository,
                           BookRepository bookRepository,
                           UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Loan> findAll() {
        return loanRepository.findAll();
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return loanRepository.findByStatus(status);
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return loanRepository.findById(id);
    }

    @Override
    public List<Loan> findByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Пользователь с id " + userId + " не найден");
        }
        return loanRepository.findByUserId(userId);
    }

    @Override
    public List<Loan> findOverdue() {
        return loanRepository.findOverdueLoans(LocalDateTime.now());
    }

    @Override
    @Transactional
    public Loan borrow(CreateLoanDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь с id " + dto.getUserId() + " не найден"));
        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Книга с id " + dto.getBookId() + " не найдена"));

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Нет свободных экземпляров книги «" + book.getTitle() + "»");
        }
        if (loanRepository.findActiveLoanByBookAndUser(book.getId(), user.getId()).isPresent()) {
            throw new BusinessRuleException("Эта книга уже выдана данному пользователю и не возвращена");
        }

        int days = dto.getLoanDays() != null ? dto.getLoanDays() : DEFAULT_LOAN_DAYS;
        LocalDateTime now = LocalDateTime.now();

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setUser(user);
        loan.setLoanDate(now);
        loan.setDueDate(now.plusDays(days));
        loan.setStatus(LoanStatus.ACTIVE);
        return loanRepository.save(loan);
    }

    @Override
    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Выдача с id " + loanId + " не найдена"));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("Книга по этой выдаче уже возвращена");
        }

        loan.setReturnDate(LocalDateTime.now());
        loan.setStatus(LoanStatus.RETURNED);

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return loanRepository.save(loan);
    }
}
