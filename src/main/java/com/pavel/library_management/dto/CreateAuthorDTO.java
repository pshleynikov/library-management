package com.pavel.library_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CreateAuthorDTO {

    @NotBlank(message = "Имя обязательно")
    private String firstName;

    @NotBlank(message = "Фамилия обязательна")
    private String lastName;

    @Past(message = "Дата рождения должна быть в прошлом")
    private LocalDate birthDate;

    @Size(max = 2000, message = "Биография не длиннее 2000 символов")
    private String biography;
}