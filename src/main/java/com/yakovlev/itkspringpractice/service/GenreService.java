package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.GenreDTO;
import com.yakovlev.itkspringpractice.model.Genre;
import com.yakovlev.itkspringpractice.repository.GenreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GenreService {

    private final GenreRepository genreRepository;

    public Page<Genre> getAllGenres(Pageable pageable) {
        return genreRepository.findAll(pageable);
    }

    public Genre getGenreById(Long id) {
        return genreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Жанр не найден с ID: " + id));
    }

    public Page<Genre> searchGenres(String name, Pageable pageable) {
        return genreRepository.searchByName(name, pageable);
    }

    public Genre createGenre(GenreDTO genreDTO) {
        if (genreRepository.existsByName(genreDTO.getName())) {
            throw new IllegalArgumentException("Жанр с названием '" + genreDTO.getName() + "' уже существует");
        }

        Genre genre = new Genre();
        genre.setName(genreDTO.getName());
        genre.setDescription(genreDTO.getDescription());

        return genreRepository.save(genre);
    }

    public Genre updateGenre(Long id, GenreDTO genreDTO) {
        Genre genre = getGenreById(id);

        if (!genre.getName().equals(genreDTO.getName()) &&
                genreRepository.existsByName(genreDTO.getName())) {
            throw new IllegalArgumentException("Жанр с названием '" + genreDTO.getName() + "' уже существует");
        }

        genre.setName(genreDTO.getName());
        genre.setDescription(genreDTO.getDescription());

        return genreRepository.save(genre);
    }

    public void deleteGenre(Long id) {
        Genre genre = getGenreById(id);
        genreRepository.delete(genre);
    }
}