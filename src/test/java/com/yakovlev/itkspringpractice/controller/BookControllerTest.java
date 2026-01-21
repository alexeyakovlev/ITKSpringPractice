package com.yakovlev.itkspringpractice.controller;

import com.yakovlev.itkspringpractice.model.Book;
import com.yakovlev.itkspringpractice.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book("Test Book", "Test Author", 2023);
        testBook.setId(1L);
    }

    @Test
    void getAllBooks_ShouldReturnListOfBooks() throws Exception {
        Book book1 = new Book("Book 1", "Author 1", 2020);
        Book book2 = new Book("Book 2", "Author 2", 2021);

        when(bookService.getAllBooks()).thenReturn(Arrays.asList(book1, book2));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Book 1"))
                .andExpect(jsonPath("$[1].title").value("Book 2"));
    }

    @Test
    void getBookById_WhenExists_ShouldReturnBook() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(Optional.of(testBook));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Book"))
                .andExpect(jsonPath("$.author").value("Test Author"))
                .andExpect(jsonPath("$.publicationYear").value(2023));
    }

    @Test
    void getBookById_WhenNotExists_ShouldReturn404() throws Exception {
        when(bookService.getBookById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBook_ShouldReturnCreatedBook() throws Exception {
        Book newBook = new Book("New Book", "New Author", 2023);
        Book savedBook = new Book("New Book", "New Author", 2023);
        savedBook.setId(1L);

        when(bookService.createBook(any(Book.class))).thenReturn(savedBook);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBook)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Book"));
    }

    @Test
    void updateBook_WhenExists_ShouldReturnUpdatedBook() throws Exception {
        Book updatedBook = new Book("Updated Book", "Updated Author", 2024);
        updatedBook.setId(1L);

        when(bookService.updateBook(anyLong(), any(Book.class))).thenReturn(updatedBook);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Book"))
                .andExpect(jsonPath("$.author").value("Updated Author"));
    }

    @Test
    void updateBook_WhenNotExists_ShouldReturn404() throws Exception {
        Book updatedBook = new Book("Updated Book", "Updated Author", 2024);

        when(bookService.updateBook(anyLong(), any(Book.class)))
                .thenThrow(new RuntimeException("Книга с ID 999 не найдена"));

        mockMvc.perform(put("/api/books/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedBook)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void searchByAuthor_ShouldReturnBooksByAuthor() throws Exception {
        Book book1 = new Book("Book 1", "Tolstoy", 1869);
        Book book2 = new Book("Book 2", "Tolstoy", 1877);

        when(bookService.findBooksByAuthor("Tolstoy")).thenReturn(Arrays.asList(book1, book2));

        mockMvc.perform(get("/api/books/search/author")
                        .param("author", "Tolstoy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("Tolstoy"))
                .andExpect(jsonPath("$[1].author").value("Tolstoy"));
    }

    @Test
    void searchByTitle_ShouldReturnBooksByTitle() throws Exception {
        Book book = new Book("War and Peace", "Tolstoy", 1869);

        when(bookService.findBooksByTitle("War")).thenReturn(Arrays.asList(book));

        mockMvc.perform(get("/api/books/search/title")
                        .param("title", "War"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("War and Peace"));
    }

    @Test
    void searchByYear_ShouldReturnBooksByYear() throws Exception {
        Book book = new Book("Book 1", "Author 1", 2020);

        when(bookService.findBooksByPublicationYear(2020)).thenReturn(Arrays.asList(book));

        mockMvc.perform(get("/api/books/search/year")
                        .param("year", "2020"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].publicationYear").value(2020));
    }
}