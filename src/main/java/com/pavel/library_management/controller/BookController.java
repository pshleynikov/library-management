package com.pavel.library_management.controller;

import com.pavel.library_management.dto.BookDTO;
import com.pavel.library_management.dto.CreateBookDTO;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET /api/books
    @GetMapping
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        return ResponseEntity.ok(toDTOList(bookService.findAll()));
    }

    // GET /api/books/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBookById(@PathVariable Long id) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга с id " + id + " не найдена"));
        return ResponseEntity.ok(convertToDTO(book));
    }

    // POST /api/books
    @PostMapping
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody CreateBookDTO dto) {
        Book saved = bookService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(saved));
    }

    // PUT /api/books/{id}
    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> updateBook(@PathVariable Long id,
                                              @Valid @RequestBody CreateBookDTO dto) {
        return ResponseEntity.ok(convertToDTO(bookService.update(id, dto)));
    }

    // DELETE /api/books/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/books/search?title=война
    @GetMapping("/search")
    public ResponseEntity<List<BookDTO>> searchBooks(@RequestParam String title) {
        return ResponseEntity.ok(toDTOList(bookService.findByTitleContaining(title)));
    }

    // GET /api/books/available
    @GetMapping("/available")
    public ResponseEntity<List<BookDTO>> getAvailableBooks() {
        return ResponseEntity.ok(toDTOList(bookService.findAvailableBooks()));
    }

    private List<BookDTO> toDTOList(List<Book> books) {
        return books.stream().map(this::convertToDTO).toList();
    }

    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setPublicationDate(book.getPublicationDate());
        dto.setAvailableCopies(book.getAvailableCopies());

        if (book.getAuthor() != null) {
            dto.setAuthorId(book.getAuthor().getId());
            dto.setAuthorName(book.getAuthor().getFirstName() + " " + book.getAuthor().getLastName());
        }
        if (book.getCategory() != null) {
            dto.setCategoryId(book.getCategory().getId());
            dto.setCategoryName(book.getCategory().getName());
        }
        return dto;
    }
}