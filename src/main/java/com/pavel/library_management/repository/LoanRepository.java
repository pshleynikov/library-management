package com.pavel.library_management.repository;

import com.pavel.library_management.entity.Loan;
import com.pavel.library_management.entity.LoanStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Override
    @EntityGraph(attributePaths = {"book", "user"})
    List<Loan> findAll();

    @Override
    @EntityGraph(attributePaths = {"book", "user"})
    Optional<Loan> findById(Long id);

    @EntityGraph(attributePaths = {"book", "user"})
    List<Loan> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"book", "user"})
    List<Loan> findByUserIdAndStatus(Long userId, LoanStatus status);

    @EntityGraph(attributePaths = {"book", "user"})
    List<Loan> findByBookId(Long bookId);

    @EntityGraph(attributePaths = {"book", "user"})
    List<Loan> findByStatus(LoanStatus status);

    @EntityGraph(attributePaths = {"book", "user"})
    @Query("SELECT l FROM Loan l WHERE l.dueDate < :currentDate "
            + "AND l.status = com.pavel.library_management.entity.LoanStatus.ACTIVE")
    List<Loan> findOverdueLoans(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT l FROM Loan l WHERE l.book.id = :bookId AND l.user.id = :userId "
            + "AND l.status = com.pavel.library_management.entity.LoanStatus.ACTIVE")
    Optional<Loan> findActiveLoanByBookAndUser(@Param("bookId") Long bookId,
                                               @Param("userId") Long userId);
}