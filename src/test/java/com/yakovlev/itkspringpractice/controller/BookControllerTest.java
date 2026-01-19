package com.yakovlev.itkspringpractice.controller;

import com.yakovlev.itkspringpractice.dto.BookDTO;
import com.yakovlev.itkspringpractice.model.Author;
import com.yakovlev.itkspringpractice.model.Book;
import com.yakovlev.itkspringpractice.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Arrays;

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

    private Book book;
    private BookDTO bookDTO;
    private Author author;

    @BeforeEach
    void setUp() {
        author = new Author();
        author.setId(1L);
        author.setFirstName("Лев");
        author.setLastName("Толстой");

        book = new Book();
        book.setId(1L);
        book.setTitle("Война и мир");
        book.setDescription("Роман-эпопея");
        book.setPublicationYear(1869);
        book.setAuthor(author);
        book.setPageCount(1225);
        book.setPrice(new BigDecimal("1500.50"));
        book.setAvailableCopies(10);
        book.setTotalCopies(15);

        bookDTO = new BookDTO();
        bookDTO.setTitle("Война и мир");
        bookDTO.setDescription("Роман-эпопея");
        bookDTO.setPublicationYear(1869);
        bookDTO.setAuthorId(1L);
        bookDTO.setPageCount(1225);
        bookDTO.setPrice(new BigDecimal("1500.50"));
        bookDTO.setAvailableCopies(10);
        bookDTO.setTotalCopies(15);
    }

    @Test
    void getAllBooks_ShouldReturnPageOfBooks() throws Exception {
        Page<Book> page = new PageImpl<>(Arrays.asList(book), PageRequest.of(0, 10), 1);
        when(bookService.getAllBooks(any())).thenReturn(page);

        mockMvc.perform(get("/books")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Война и мир"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getBookById_ShouldReturnBook() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Война и мир"));
    }

    @Test
    void createBook_ShouldReturnCreatedBook() throws Exception {
        when(bookService.createBook(any(BookDTO.class))).thenReturn(book);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createBook_InvalidData_ShouldReturn400() throws Exception {
        bookDTO.setTitle(""); // Пустое название

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateBook_ShouldReturnUpdatedBook() throws Exception {
        when(bookService.updateBook(anyLong(), any(BookDTO.class))).thenReturn(book);

        mockMvc.perform(put("/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteBook_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAvailableBooks_ShouldReturnOnlyAvailableBooks() throws Exception {
        Page<Book> page = new PageImpl<>(Arrays.asList(book), PageRequest.of(0, 10), 1);
        when(bookService.getAvailableBooks(any())).thenReturn(page);

        mockMvc.perform(get("/books/available")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].availableCopies").value(10));
    }

    @Test
    void borrowBook_ShouldDecreaseAvailableCopies() throws Exception {
        Book borrowedBook = new Book();
        borrowedBook.setId(1L);
        borrowedBook.setAvailableCopies(9);
        borrowedBook.setTotalCopies(15);

        when(bookService.borrowBook(1L)).thenReturn(borrowedBook);

        mockMvc.perform(patch("/books/1/borrow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(9));
    }
}