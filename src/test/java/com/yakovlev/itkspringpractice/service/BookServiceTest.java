package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.model.Book;
import com.yakovlev.itkspringpractice.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book("Test Book", "Test Author", 2023);
        testBook.setId(1L);
    }

    @Test
    void testGetAllBooks() {
        // Given
        List<Book> books = Arrays.asList(
                new Book("Book 1", "Author 1", 2020),
                new Book("Book 2", "Author 2", 2021)
        );

        when(bookRepository.findAll()).thenReturn(books);

        // When
        List<Book> result = bookService.getAllBooks();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Book 1");
        assertThat(result.get(1).getTitle()).isEqualTo("Book 2");

        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void testGetBookById_WhenExists() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        // When
        Optional<Book> result = bookService.getBookById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Test Book");
        assertThat(result.get().getId()).isEqualTo(1L);

        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void testGetBookById_WhenNotExists() {
        // Given
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Book> result = bookService.getBookById(999L);

        // Then
        assertThat(result).isEmpty();

        verify(bookRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateBook() {
        // Given
        Book newBook = new Book("New Book", "New Author", 2023);
        Book savedBook = new Book("New Book", "New Author", 2023);
        savedBook.setId(1L);

        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        // When
        Book result = bookService.createBook(newBook);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("New Book");

        verify(bookRepository, times(1)).save(newBook);
    }

    @Test
    void testUpdateBook_WhenExists() {
        // Given
        Book updatedBook = new Book("Updated Book", "Updated Author", 2024);
        updatedBook.setId(1L);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);

        // When
        Book result = bookService.updateBook(1L, updatedBook);

        // Then
        assertThat(result.getTitle()).isEqualTo("Updated Book");
        assertThat(result.getAuthor()).isEqualTo("Updated Author");
        assertThat(result.getPublicationYear()).isEqualTo(2024);

        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).save(updatedBook);
    }

    @Test
    void testUpdateBook_WhenNotExists() {
        // Given
        Book updatedBook = new Book("Updated Book", "Updated Author", 2024);

        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bookService.updateBook(999L, updatedBook))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Книга с ID 999 не найдена");

        verify(bookRepository, times(1)).findById(999L);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testDeleteBook() {
        // When
        bookService.deleteBook(1L);

        // Then
        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void testFindBooksByAuthor() {
        // Given
        List<Book> books = Arrays.asList(
                new Book("Book 1", "Tolstoy", 1869),
                new Book("Book 2", "Tolstoy", 1877)
        );

        when(bookRepository.findByAuthor(anyString())).thenReturn(books);

        // When
        List<Book> result = bookService.findBooksByAuthor("Tolstoy");

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getAuthor()).isEqualTo("Tolstoy");
        assertThat(result.get(1).getAuthor()).isEqualTo("Tolstoy");

        verify(bookRepository, times(1)).findByAuthor("Tolstoy");
    }

    @Test
    void testFindBooksByTitle() {
        // Given
        List<Book> books = Arrays.asList(
                new Book("War and Peace", "Tolstoy", 1869)
        );

        when(bookRepository.findByTitle(anyString())).thenReturn(books);

        // When
        List<Book> result = bookService.findBooksByTitle("War");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("War and Peace");

        verify(bookRepository, times(1)).findByTitle("War");
    }

    @Test
    void testFindBooksByPublicationYear() {
        // Given
        List<Book> books = Arrays.asList(
                new Book("Book 1", "Author 1", 2020),
                new Book("Book 2", "Author 2", 2020)
        );

        when(bookRepository.findByPublicationYear(anyInt())).thenReturn(books);

        // When
        List<Book> result = bookService.findBooksByPublicationYear(2020);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getPublicationYear()).isEqualTo(2020);
        assertThat(result.get(1).getPublicationYear()).isEqualTo(2020);

        verify(bookRepository, times(1)).findByPublicationYear(2020);
    }
}