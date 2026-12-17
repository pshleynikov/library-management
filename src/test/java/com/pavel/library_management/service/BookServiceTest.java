package com.pavel.library_management.service;

import com.pavel.library_management.dto.CreateBookDTO;
import com.pavel.library_management.entity.Author;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.entity.Category;
import com.pavel.library_management.exception.DuplicateResourceException;
import com.pavel.library_management.exception.ResourceNotFoundException;
import com.pavel.library_management.repository.AuthorRepository;
import com.pavel.library_management.repository.BookRepository;
import com.pavel.library_management.repository.CategoryRepository;
import com.pavel.library_management.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Author testAuthor;
    private Category testCategory;
    private Book testBook;

    @BeforeEach
    void setUp() {
        testAuthor = new Author("Лев", "Толстой");
        testAuthor.setId(1L);

        testCategory = new Category("Художественная литература", "Романы");
        testCategory.setId(1L);

        testBook = new Book("Война и мир", "978-5-17-123456-7",
                LocalDate.of(1869, 1, 1), 5);
        testBook.setId(1L);
        testBook.setAuthor(testAuthor);
        testBook.setCategory(testCategory);
    }

    private CreateBookDTO buildDto(String isbn, Long authorId, Long categoryId) {
        CreateBookDTO dto = new CreateBookDTO();
        dto.setTitle("Война и мир");
        dto.setIsbn(isbn);
        dto.setPublicationDate(LocalDate.of(1869, 1, 1));
        dto.setAvailableCopies(5);
        dto.setAuthorId(authorId);
        dto.setCategoryId(categoryId);
        return dto;
    }

    @Test
    void findAll_ShouldReturnAllBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(testBook));

        List<Book> result = bookService.findAll();

        assertEquals(1, result.size());
        assertEquals("Война и мир", result.get(0).getTitle());
        verify(bookRepository).findAll();
    }

    @Test
    void findById_WhenBookExists_ShouldReturnBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        Optional<Book> result = bookService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Война и мир", result.get().getTitle());
    }

    @Test
    void findById_WhenBookNotExists_ShouldReturnEmpty() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertFalse(bookService.findById(999L).isPresent());
    }

    @Test
    void save_ShouldReturnSavedBook() {
        when(bookRepository.save(testBook)).thenReturn(testBook);

        Book result = bookService.save(testBook);

        assertEquals("Война и мир", result.getTitle());
        verify(bookRepository).save(testBook);
    }

    @Test
    void deleteById_WhenBookExists_ShouldDelete() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteById(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void deleteById_WhenBookNotExists_ShouldThrowNotFound() {
        when(bookRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteById(999L));

        verify(bookRepository, never()).deleteById(anyLong());
    }

    @Test
    void findByTitleContaining_ShouldReturnMatchingBooks() {
        when(bookRepository.findByTitleContainingIgnoreCase("война")).thenReturn(List.of(testBook));

        List<Book> result = bookService.findByTitleContaining("война");

        assertEquals(1, result.size());
        verify(bookRepository).findByTitleContainingIgnoreCase("война");
    }

    @Test
    void findByAuthorId_ShouldReturnBooksByAuthor() {
        when(bookRepository.findByAuthorId(1L)).thenReturn(List.of(testBook));

        List<Book> result = bookService.findByAuthorId(1L);

        assertEquals(1, result.size());
        verify(bookRepository).findByAuthorId(1L);
    }

    @Test
    void findAvailableBooks_ShouldReturnBooksWithCopies() {
        when(bookRepository.findByAvailableCopiesGreaterThan(0)).thenReturn(List.of(testBook));

        List<Book> result = bookService.findAvailableBooks();

        assertEquals(1, result.size());
        verify(bookRepository).findByAvailableCopiesGreaterThan(0);
    }

    @Test
    void create_WithValidData_ShouldSaveBookWithAuthorAndCategory() {
        CreateBookDTO dto = buildDto("978-5-17-123456-7", 1L, 1L);
        when(bookRepository.findByIsbn("978-5-17-123456-7")).thenReturn(Optional.empty());
        when(authorRepository.findById(1L)).thenReturn(Optional.of(testAuthor));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book result = bookService.create(dto);

        assertEquals("Война и мир", result.getTitle());
        assertEquals("978-5-17-123456-7", result.getIsbn());
        assertEquals(5, result.getAvailableCopies());
        assertSame(testAuthor, result.getAuthor());
        assertSame(testCategory, result.getCategory());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void create_WithDuplicateIsbn_ShouldThrowDuplicate() {
        CreateBookDTO dto = buildDto("978-5-17-123456-7", 1L, 1L);
        when(bookRepository.findByIsbn("978-5-17-123456-7")).thenReturn(Optional.of(testBook));

        assertThrows(DuplicateResourceException.class, () -> bookService.create(dto));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void create_WhenAuthorNotFound_ShouldThrowNotFound() {
        CreateBookDTO dto = buildDto("978-0-00-000000-0", 99L, 1L);
        when(bookRepository.findByIsbn("978-0-00-000000-0")).thenReturn(Optional.empty());
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.create(dto));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void update_WithValidData_ShouldUpdateBook() {
        CreateBookDTO dto = buildDto("978-5-17-123456-7", 1L, 1L);
        dto.setTitle("Война и мир. Том 1");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        // найдена та же самая книга: это не дубликат
        when(bookRepository.findByIsbn("978-5-17-123456-7")).thenReturn(Optional.of(testBook));
        when(authorRepository.findById(1L)).thenReturn(Optional.of(testAuthor));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book result = bookService.update(1L, dto);

        assertEquals("Война и мир. Том 1", result.getTitle());
        verify(bookRepository).save(testBook);
    }

    @Test
    void update_WhenBookNotFound_ShouldThrowNotFound() {
        CreateBookDTO dto = buildDto("978-5-17-123456-7", 1L, 1L);
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.update(999L, dto));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void update_WithIsbnOfAnotherBook_ShouldThrowDuplicate() {
        Book other = new Book("Другая книга", "978-5-17-999999-9",
                LocalDate.of(2000, 1, 1), 1);
        other.setId(2L);
        CreateBookDTO dto = buildDto("978-5-17-999999-9", 1L, 1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.findByIsbn("978-5-17-999999-9")).thenReturn(Optional.of(other));

        assertThrows(DuplicateResourceException.class, () -> bookService.update(1L, dto));

        verify(bookRepository, never()).save(any(Book.class));
    }
}