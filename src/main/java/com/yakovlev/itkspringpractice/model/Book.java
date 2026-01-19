package com.yakovlev.itkspringpractice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "books")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название книги обязательно")
    @Size(min = 1, max = 255, message = "Название книги должно быть от 1 до 255 символов")
    @Column(nullable = false)
    private String title;

    @Size(max = 2000, message = "Описание не должно превышать 2000 символов")
    private String description;

    @Min(value = 0, message = "Год издания не может быть отрицательным")
    @Max(value = 2026, message = "Год издания не может быть больше 2026")
    @Column(name = "publication_year")
    private Integer publicationYear;

    @NotNull(message = "Автор обязателен")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_genres",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private Set<Genre> genres = new HashSet<>();

    @Min(value = 0, message = "Количество страниц не может быть отрицательным")
    @Column(name = "page_count")
    private Integer pageCount;

    @DecimalMin(value = "0.0", message = "Цена не может быть отрицательной")
    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "publisher")
    private String publisher;

    @Column(name = "language")
    private String language;

    @Column(name = "available_copies")
    @Min(value = 0, message = "Количество доступных копий не может быть отрицательным")
    private Integer availableCopies;

    @Column(name = "total_copies")
    @Min(value = 0, message = "Общее количество копий не может быть отрицательным")
    private Integer totalCopies;

    @Column(name = "created_at")
    private LocalDate createdAt;

    public void addGenre(Genre genre) {
        this.genres.add(genre);
    }

    public void removeGenre(Genre genre) {
        this.genres.remove(genre);
    }

    public void updateAvailableCopies(int delta) {
        this.availableCopies += delta;
        if (this.availableCopies < 0) {
            this.availableCopies = 0;
        }
        if (this.availableCopies > this.totalCopies) {
            this.availableCopies = this.totalCopies;
        }
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDate.now();
        }
        if (availableCopies == null) {
            availableCopies = 0;
        }
        if (totalCopies == null) {
            totalCopies = 0;
        }
    }
}