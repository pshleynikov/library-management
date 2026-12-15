package com.pavel.library_management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateCategoryDTO {

    @NotBlank(message = "Название категории обязательно")
    private String name;

    private String description;
}