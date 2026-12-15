package com.pavel.library_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CreateBookDTO {

    @NotBlank(message = "Название книги обязательно")
    private String title;

    @NotBlank(message = "ISBN обязателен")
    private String isbn;

    @NotNull(message = "Дата публикации обязательна")
    private LocalDate publicationDate;

    @NotNull(message = "Количество копий обязательно")
    @PositiveOrZero(message = "Количество копий не может быть отрицательным")
    private Integer availableCopies;

    @NotNull(message = "ID автора обязателен")
    private Long authorId;

    @NotNull(message = "ID категории обязателен")
    private Long categoryId;
}
