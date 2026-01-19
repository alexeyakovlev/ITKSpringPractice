package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.AuthorDTO;
import com.yakovlev.itkspringpractice.model.Author;
import com.yakovlev.itkspringpractice.repository.AuthorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;

    public Page<Author> getAllAuthors(Pageable pageable) {
        return authorRepository.findAll(pageable);
    }

    public Author getAuthorById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Автор не найден с ID: " + id));
    }

    public Page<Author> searchAuthors(String name, Pageable pageable) {
        return authorRepository.searchByName(name, pageable);
    }

    public Page<Author> getAuthorsByNationality(String nationality, Pageable pageable) {
        return authorRepository.findByNationality(nationality, pageable);
    }

    public Author createAuthor(AuthorDTO authorDTO) {
        if (authorRepository.existsByFirstNameAndLastName(
                authorDTO.getFirstName(), authorDTO.getLastName())) {
            throw new IllegalArgumentException("Автор " + authorDTO.getFirstName() + " " +
                    authorDTO.getLastName() + " уже существует");
        }

        Author author = new Author();
        author.setFirstName(authorDTO.getFirstName());
        author.setLastName(authorDTO.getLastName());
        author.setBirthDate(authorDTO.getBirthDate());
        author.setDeathDate(authorDTO.getDeathDate());
        author.setNationality(authorDTO.getNationality());

        return authorRepository.save(author);
    }

    public Author updateAuthor(Long id, AuthorDTO authorDTO) {
        Author author = getAuthorById(id);

        if (!author.getFirstName().equals(authorDTO.getFirstName()) ||
                !author.getLastName().equals(authorDTO.getLastName())) {
            if (authorRepository.existsByFirstNameAndLastName(
                    authorDTO.getFirstName(), authorDTO.getLastName())) {
                throw new IllegalArgumentException("Автор " + authorDTO.getFirstName() + " " +
                        authorDTO.getLastName() + " уже существует");
            }
        }

        author.setFirstName(authorDTO.getFirstName());
        author.setLastName(authorDTO.getLastName());
        author.setBirthDate(authorDTO.getBirthDate());
        author.setDeathDate(authorDTO.getDeathDate());
        author.setNationality(authorDTO.getNationality());

        return authorRepository.save(author);
    }

    public void deleteAuthor(Long id) {
        Author author = getAuthorById(id);
        authorRepository.delete(author);
    }
}
