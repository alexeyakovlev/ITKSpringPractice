package com.yakovlev.itkspringpractice.controller;

import com.yakovlev.itkspringpractice.dto.BookDTO;
import com.yakovlev.itkspringpractice.model.Book;
import com.yakovlev.itkspringpractice.service.BookService;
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
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<Page<Book>> getAllBooks(
            @PageableDefault(size = 10, sort = "title", direction = Sort.Direction.ASC)
            Pageable pageable) {

        Page<Book> books = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Book>> searchBooks(
            @RequestParam String keyword,
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Book> books = bookService.searchBooks(keyword, pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<Page<Book>> getBooksByAuthor(
            @PathVariable Long authorId,
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Book> books = bookService.getBooksByAuthor(authorId, pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/genre/{genreId}")
    public ResponseEntity<Page<Book>> getBooksByGenre(
            @PathVariable Long genreId,
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Book> books = bookService.getBooksByGenre(genreId, pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/available")
    public ResponseEntity<Page<Book>> getAvailableBooks(
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Book> books = bookService.getAvailableBooks(pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/latest")
    public ResponseEntity<Page<Book>> getLatestBooks(
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Book> books = bookService.getLatestBooks(pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return ResponseEntity.ok(book);
    }

    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody BookDTO bookDTO) {
        Book createdBook = bookService.createBook(bookDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDTO bookDTO) {

        Book updatedBook = bookService.updateBook(id, bookDTO);
        return ResponseEntity.ok(updatedBook);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/borrow")
    public ResponseEntity<Book> borrowBook(@PathVariable Long id) {
        Book book = bookService.borrowBook(id);
        return ResponseEntity.ok(book);
    }

    @PatchMapping("/{id}/return")
    public ResponseEntity<Book> returnBook(@PathVariable Long id) {
        Book book = bookService.returnBook(id);
        return ResponseEntity.ok(book);
    }

    @PatchMapping("/{id}/copies")
    public ResponseEntity<Book> updateBookCopies(
            @PathVariable Long id,
            @RequestParam Integer delta) {

        Book book = bookService.updateBookCopies(id, delta);
        return ResponseEntity.ok(book);
    }
}
