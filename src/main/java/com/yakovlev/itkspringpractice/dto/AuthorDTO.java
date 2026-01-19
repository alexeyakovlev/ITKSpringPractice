package com.yakovlev.itkspringpractice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorDTO {

    @NotBlank(message = "Имя автора обязательно")
    @Size(min = 2, max = 100, message = "Имя автора должно быть от 2 до 100 символов")
    private String firstName;

    @NotBlank(message = "Фамилия автора обязательна")
    @Size(min = 2, max = 100, message = "Фамилия автора должна быть от 2 до 100 символов")
    private String lastName;

    private LocalDate birthDate;
    private LocalDate deathDate;
    private String nationality;
}