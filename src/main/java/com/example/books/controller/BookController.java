package com.example.books.controller;

import com.example.books.model.dto.bookDto.BookCreateDto;
import com.example.books.model.dto.bookDto.BookDto;
import com.example.books.model.dto.bookDto.BookUpdateDto;
import com.example.books.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/books")
public class BookController {
    private final BookService bookService;

    @GetMapping
    public Page<BookDto> getAll(@PageableDefault(size = 20, sort = "bookTitle") Pageable pageable) {
        return bookService.getAll(pageable);
    }

    @GetMapping("/{isbn}")
    public BookDto getById(@PathVariable String isbn) {
        return bookService.getById(isbn);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDto create(@Valid @RequestBody BookCreateDto dto) {
        return bookService.create(dto);
    }

    @PutMapping("/{isbn}")
    public BookDto update(@PathVariable String isbn, @Valid @RequestBody BookUpdateDto dto) {
        return bookService.update(isbn, dto);
    }

    @DeleteMapping("/{isbn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String isbn) {
        bookService.delete(isbn);
    }
}
