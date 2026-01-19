package com.yakovlev.itkspringpractice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {

    @NotBlank(message = "Название книги обязательно")
    @Size(min = 1, max = 255, message = "Название книги должно быть от 1 до 255 символов")
    private String title;

    @Size(max = 2000, message = "Описание не должно превышать 2000 символов")
    private String description;

    @Min(value = 0, message = "Год издания не может быть отрицательным")
    @Max(value = 2026, message = "Год издания не может быть больше 2026")
    private Integer publicationYear;

    @NotNull(message = "ID автора обязателен")
    private Long authorId;

    private Set<Long> genreIds;

    @Min(value = 0, message = "Количество страниц не может быть отрицательным")
    private Integer pageCount;

    @DecimalMin(value = "0.0", message = "Цена не может быть отрицательной")
    private BigDecimal price;

    private String publisher;
    private String language;

    @Min(value = 0, message = "Количество доступных копий не может быть отрицательным")
    private Integer availableCopies;

    @Min(value = 0, message = "Общее количество копий не может быть отрицательным")
    private Integer totalCopies;
}
