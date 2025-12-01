package com.example.books.controller;

import com.example.books.model.dto.BookDto;
import com.example.books.service.BookService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<BookDto>> getAll() {
        return ResponseEntity.ok(bookService.getAll());
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<BookDto> getById(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getById(isbn));
    }

    @PostMapping
    public ResponseEntity<BookDto> create(@RequestBody BookDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(dto));
    }

    @PutMapping("/{isbn}")
    public ResponseEntity<BookDto> update(@PathVariable String isbn, @RequestBody BookDto dto) {
        return ResponseEntity.ok(bookService.update(isbn, dto));
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> delete(@PathVariable String isbn) {
        bookService.delete(isbn);
        return ResponseEntity.noContent().build();
    }
}
