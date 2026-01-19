package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.BookDTO;
import com.yakovlev.itkspringpractice.model.Author;
import com.yakovlev.itkspringpractice.model.Book;
import com.yakovlev.itkspringpractice.model.Genre;
import com.yakovlev.itkspringpractice.repository.AuthorRepository;
import com.yakovlev.itkspringpractice.repository.BookRepository;
import com.yakovlev.itkspringpractice.repository.GenreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Книга не найдена с ID: " + id));
    }

    public Page<Book> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.searchByKeyword(keyword, pageable);
    }

    public Page<Book> getBooksByAuthor(Long authorId, Pageable pageable) {
        return bookRepository.findByAuthorId(authorId, pageable);
    }

    public Page<Book> getBooksByGenre(Long genreId, Pageable pageable) {
        return bookRepository.findByGenreId(genreId, pageable);
    }

    public Page<Book> getAvailableBooks(Pageable pageable) {
        return bookRepository.findAvailableBooks(pageable);
    }

    public Page<Book> getLatestBooks(Pageable pageable) {
        return bookRepository.findLatestBooks(pageable);
    }

    public Book createBook(BookDTO bookDTO) {
        Author author = authorRepository.findById(bookDTO.getAuthorId())
                .orElseThrow(() -> new EntityNotFoundException("Автор не найден с ID: " + bookDTO.getAuthorId()));

        Book book = new Book();
        book.setTitle(bookDTO.getTitle());
        book.setDescription(bookDTO.getDescription());
        book.setPublicationYear(bookDTO.getPublicationYear());
        book.setAuthor(author);
        book.setPageCount(bookDTO.getPageCount());
        book.setPrice(bookDTO.getPrice());
        book.setPublisher(bookDTO.getPublisher());
        book.setLanguage(bookDTO.getLanguage());
        book.setAvailableCopies(bookDTO.getAvailableCopies() != null ? bookDTO.getAvailableCopies() : 0);
        book.setTotalCopies(bookDTO.getTotalCopies() != null ? bookDTO.getTotalCopies() : 0);

        if (bookDTO.getGenreIds() != null && !bookDTO.getGenreIds().isEmpty()) {
            Set<Genre> genres = new HashSet<>();
            for (Long genreId : bookDTO.getGenreIds()) {
                Genre genre = genreRepository.findById(genreId)
                        .orElseThrow(() -> new EntityNotFoundException("Жанр не найден с ID: " + genreId));
                genres.add(genre);
            }
            book.setGenres(genres);
        }

        return bookRepository.save(book);
    }

    public Book updateBook(Long id, BookDTO bookDTO) {
        Book book = getBookById(id);

        if (!book.getAuthor().getId().equals(bookDTO.getAuthorId())) {
            Author author = authorRepository.findById(bookDTO.getAuthorId())
                    .orElseThrow(() -> new EntityNotFoundException("Автор не найден с ID: " + bookDTO.getAuthorId()));
            book.setAuthor(author);
        }

        book.setTitle(bookDTO.getTitle());
        book.setDescription(bookDTO.getDescription());
        book.setPublicationYear(bookDTO.getPublicationYear());
        book.setPageCount(bookDTO.getPageCount());
        book.setPrice(bookDTO.getPrice());
        book.setPublisher(bookDTO.getPublisher());
        book.setLanguage(bookDTO.getLanguage());
        book.setAvailableCopies(bookDTO.getAvailableCopies() != null ? bookDTO.getAvailableCopies() : book.getAvailableCopies());
        book.setTotalCopies(bookDTO.getTotalCopies() != null ? bookDTO.getTotalCopies() : book.getTotalCopies());

        if (bookDTO.getGenreIds() != null) {
            Set<Genre> genres = new HashSet<>();
            for (Long genreId : bookDTO.getGenreIds()) {
                Genre genre = genreRepository.findById(genreId)
                        .orElseThrow(() -> new EntityNotFoundException("Жанр не найден с ID: " + genreId));
                genres.add(genre);
            }
            book.setGenres(genres);
        }

        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        Book book = getBookById(id);
        bookRepository.delete(book);
    }

    public Book borrowBook(Long id) {
        Book book = getBookById(id);
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Нет доступных копий книги для выдачи");
        }
        book.updateAvailableCopies(-1);
        return bookRepository.save(book);
    }

    public Book returnBook(Long id) {
        Book book = getBookById(id);
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new IllegalStateException("Все копии книги уже возвращены");
        }
        book.updateAvailableCopies(1);
        return bookRepository.save(book);
    }

    public Book updateBookCopies(Long id, Integer delta) {
        Book book = getBookById(id);
        book.updateAvailableCopies(delta);
        book.setTotalCopies(book.getTotalCopies() + delta);
        return bookRepository.save(book);
    }
}