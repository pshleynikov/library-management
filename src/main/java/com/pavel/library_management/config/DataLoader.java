package com.pavel.library_management.config;

import com.pavel.library_management.entity.Author;
import com.pavel.library_management.entity.Book;
import com.pavel.library_management.entity.Category;
import com.pavel.library_management.entity.Role;
import com.pavel.library_management.entity.User;
import com.pavel.library_management.repository.AuthorRepository;
import com.pavel.library_management.repository.BookRepository;
import com.pavel.library_management.repository.CategoryRepository;
import com.pavel.library_management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import org.springframework.context.annotation.Profile;

@Component
@Profile("!test")
public class DataLoader implements CommandLineRunner {

    private static final String TEST_PASSWORD = "password123";

    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(AuthorRepository authorRepository,
                      CategoryRepository categoryRepository,
                      BookRepository bookRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (bookRepository.count() == 0) {
            loadData();
        }
        printDemo();
    }

    private void loadData() {
        Category fiction = categoryRepository.save(
                new Category("Художественная литература", "Романы, повести, рассказы"));
        categoryRepository.save(new Category("Научная литература", "Учебники, научные труды"));
        categoryRepository.save(new Category("История", "Исторические книги"));

        Author tolstoy = new Author("Лев", "Толстой");
        tolstoy.setBirthDate(LocalDate.of(1828, 9, 9));
        tolstoy.setBiography("Русский писатель и мыслитель");
        authorRepository.save(tolstoy);

        Author pushkin = new Author("Александр", "Пушкин");
        pushkin.setBirthDate(LocalDate.of(1799, 6, 6));
        pushkin.setBiography("Русский поэт, драматург и прозаик");
        authorRepository.save(pushkin);

        Book warAndPeace = new Book("Война и мир", "978-5-17-123456-7",
                LocalDate.of(1869, 1, 1), 5);
        warAndPeace.setAuthor(tolstoy);
        warAndPeace.setCategory(fiction);
        bookRepository.save(warAndPeace);

        Book onegin = new Book("Евгений Онегин", "978-5-17-123457-4",
                LocalDate.of(1833, 1, 1), 3);
        onegin.setAuthor(pushkin);
        onegin.setCategory(fiction);
        bookRepository.save(onegin);

        User admin = new User("admin@library.com", passwordEncoder.encode(TEST_PASSWORD),
                "Администратор", "Системы");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        User librarian = new User("librarian@library.com", passwordEncoder.encode(TEST_PASSWORD),
                "Библиотекарь", "Главный");
        userRepository.save(librarian);

        System.out.println("Тестовые данные загружены успешно!");
    }

    private void printDemo() {
        System.out.println("=== Все книги ===");
        bookRepository.findAll().forEach(b -> System.out.println(b.getTitle()));

        System.out.println("=== Поиск по названию 'война' ===");
        bookRepository.findByTitleContainingIgnoreCase("война")
                .forEach(b -> System.out.println(b.getTitle()));

        System.out.println("=== Доступные книги ===");
        bookRepository.findByAvailableCopiesGreaterThan(0)
                .forEach(b -> System.out.println(b.getTitle() + ", копий: " + b.getAvailableCopies()));

        System.out.println("=== Книга по ISBN ===");
        bookRepository.findByIsbn("978-5-17-123457-4")
                .ifPresent(b -> System.out.println(b.getTitle()));

        System.out.println("=== Пользователь по email ===");
        userRepository.findByEmail("admin@library.com")
                .ifPresent(u -> System.out.println(u.getFirstName() + " " + u.getLastName()));

        System.out.println("=== Категория по названию ===");
        categoryRepository.findByName("История")
                .ifPresent(c -> System.out.println(c.getName()));
    }
}