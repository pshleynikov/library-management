package com.pavel.library_management.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateLoanDTO {

    @NotNull(message = "ID книги обязателен")
    private Long bookId;

    @NotNull(message = "ID пользователя обязателен")
    private Long userId;

    @Min(value = 1, message = "Срок выдачи не менее 1 дня")
    @Max(value = 60, message = "Срок выдачи не более 60 дней")
    private Integer loanDays; // необязательное поле, по умолчанию 14 дней
}
