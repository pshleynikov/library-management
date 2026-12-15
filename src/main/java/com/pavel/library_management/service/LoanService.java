package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateLoanDTO;
import com.pavel.library_management.entity.Loan;
import com.pavel.library_management.entity.LoanStatus;

import java.util.List;
import java.util.Optional;

public interface LoanService {

    List<Loan> findAll();

    List<Loan> findByStatus(LoanStatus status);

    Optional<Loan> findById(Long id);

    List<Loan> findByUserId(Long userId);

    List<Loan> findOverdue();

    Loan borrow(CreateLoanDTO dto);

    Loan returnBook(Long loanId);
}