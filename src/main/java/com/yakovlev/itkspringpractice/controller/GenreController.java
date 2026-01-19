package com.yakovlev.itkspringpractice.controller;

import com.yakovlev.itkspringpractice.dto.GenreDTO;
import com.yakovlev.itkspringpractice.model.Genre;
import com.yakovlev.itkspringpractice.service.GenreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/genres")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    @GetMapping
    public ResponseEntity<Page<Genre>> getAllGenres(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC)
            Pageable pageable) {

        Page<Genre> genres = genreService.getAllGenres(pageable);
        return ResponseEntity.ok(genres);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Genre>> searchGenres(
            @RequestParam String name,
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Genre> genres = genreService.searchGenres(name, pageable);
        return ResponseEntity.ok(genres);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Genre> getGenreById(@PathVariable Long id) {
        Genre genre = genreService.getGenreById(id);
        return ResponseEntity.ok(genre);
    }

    @PostMapping
    public ResponseEntity<Genre> createGenre(@Valid @RequestBody GenreDTO genreDTO) {
        Genre createdGenre = genreService.createGenre(genreDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGenre);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Genre> updateGenre(
            @PathVariable Long id,
            @Valid @RequestBody GenreDTO genreDTO) {

        Genre updatedGenre = genreService.updateGenre(id, genreDTO);
        return ResponseEntity.ok(updatedGenre);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGenre(@PathVariable Long id) {
        genreService.deleteGenre(id);
        return ResponseEntity.noContent().build();
    }
}