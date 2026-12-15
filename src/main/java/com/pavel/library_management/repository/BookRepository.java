package com.pavel.library_management.repository;

import com.pavel.library_management.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Override
    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findAll();

    @Override
    @EntityGraph(attributePaths = {"author", "category"})
    Optional<Book> findById(Long id);

    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByTitleContainingIgnoreCase(String title);

    @EntityGraph(attributePaths = {"author", "category"})
    Optional<Book> findByIsbn(String isbn);

    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByAuthorId(Long authorId);

    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByAvailableCopiesGreaterThan(Integer copies);

    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')) "
            + "AND b.author.lastName = :authorLastName")
    List<Book> findByTitleAndAuthor(@Param("title") String title,
                                    @Param("authorLastName") String authorLastName);

    @Query("SELECT DISTINCT l.book FROM Loan l WHERE l.dueDate < CURRENT_TIMESTAMP "
            + "AND l.status = com.pavel.library_management.entity.LoanStatus.ACTIVE")
    List<Book> findOverdueBooks();
}