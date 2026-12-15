package com.pavel.library_management.repository;

import com.pavel.library_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);

    boolean existsByEmail(String email);

    @Query("SELECT DISTINCT u FROM User u JOIN u.loans l "
            + "WHERE l.status = com.pavel.library_management.entity.LoanStatus.ACTIVE")
    List<User> findUsersWithActiveLoans();
}