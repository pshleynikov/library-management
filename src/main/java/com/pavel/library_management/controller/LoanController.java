package com.pavel.library_management.controller;

import com.pavel.library_management.dto.CreateLoanDTO;
import com.pavel.library_management.dto.LoanDTO;
import com.pavel.library_management.entity.Loan;
import com.pavel.library_management.entity.LoanStatus;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    // GET /api/loans  или  GET /api/loans?status=ACTIVE
    @GetMapping
    public ResponseEntity<List<LoanDTO>> getAllLoans(@RequestParam(required = false) LoanStatus status) {
        List<Loan> loans = (status == null) ? loanService.findAll() : loanService.findByStatus(status);
        return ResponseEntity.ok(toDTOList(loans));
    }

    // GET /api/loans/{id}
    @GetMapping("/{id}")
    public ResponseEntity<LoanDTO> getLoanById(@PathVariable Long id) {
        Loan loan = loanService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Выдача с id " + id + " не найдена"));
        return ResponseEntity.ok(convertToDTO(loan));
    }

    // GET /api/loans/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoanDTO>> getLoansByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(toDTOList(loanService.findByUserId(userId)));
    }

    // GET /api/loans/overdue
    @GetMapping("/overdue")
    public ResponseEntity<List<LoanDTO>> getOverdueLoans() {
        return ResponseEntity.ok(toDTOList(loanService.findOverdue()));
    }

    // POST /api/loans  (оформить выдачу)
    @PostMapping
    public ResponseEntity<LoanDTO> borrowBook(@Valid @RequestBody CreateLoanDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(loanService.borrow(dto)));
    }

    // POST /api/loans/{id}/return  (вернуть книгу)
    @PostMapping("/{id}/return")
    public ResponseEntity<LoanDTO> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(convertToDTO(loanService.returnBook(id)));
    }

    private List<LoanDTO> toDTOList(List<Loan> loans) {
        return loans.stream().map(this::convertToDTO).toList();
    }

    private LoanDTO convertToDTO(Loan loan) {
        return new LoanDTO(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getUser().getId(),
                loan.getUser().getEmail(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus());
    }
}