package com.yakovlev.itkspringpractice.dto;

/**
 * Created by alexi on 19.01.2026
 */

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenreDTO {

    @NotBlank(message = "Название жанра обязательно")
    private String name;

    private String description;
}