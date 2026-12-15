package com.pavel.library_management.controller;

import com.pavel.library_management.dto.AuthorDTO;
import com.pavel.library_management.dto.CreateAuthorDTO;
import com.pavel.library_management.entity.Author;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.service.AuthorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    // GET /api/authors
    @GetMapping
    public ResponseEntity<List<AuthorDTO>> getAllAuthors() {
        return ResponseEntity.ok(authorService.findAll().stream().map(this::convertToDTO).toList());
    }

    // GET /api/authors/{id}
    @GetMapping("/{id}")
    public ResponseEntity<AuthorDTO> getAuthorById(@PathVariable Long id) {
        Author author = authorService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автор с id " + id + " не найден"));
        return ResponseEntity.ok(convertToDTO(author));
    }

    // GET /api/authors/search?name=пушкин
    @GetMapping("/search")
    public ResponseEntity<List<AuthorDTO>> searchAuthors(@RequestParam String name) {
        return ResponseEntity.ok(authorService.search(name).stream().map(this::convertToDTO).toList());
    }

    // POST /api/authors
    @PostMapping
    public ResponseEntity<AuthorDTO> createAuthor(@Valid @RequestBody CreateAuthorDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(authorService.create(dto)));
    }

    // PUT /api/authors/{id}
    @PutMapping("/{id}")
    public ResponseEntity<AuthorDTO> updateAuthor(@PathVariable Long id,
                                                  @Valid @RequestBody CreateAuthorDTO dto) {
        return ResponseEntity.ok(convertToDTO(authorService.update(id, dto)));
    }

    // DELETE /api/authors/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        authorService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private AuthorDTO convertToDTO(Author author) {
        return new AuthorDTO(author.getId(), author.getFirstName(), author.getLastName(),
                author.getBirthDate(), author.getBiography());
    }
}