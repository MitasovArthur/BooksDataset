package com.example.books.service;

import com.example.books.model.dto.bookDto.BookCreateDto;
import com.example.books.model.dto.bookDto.BookDto;
import com.example.books.model.dto.bookDto.BookUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {
    Page<BookDto> getAll(Pageable pageable);

    BookDto getById(String isbn);

    BookDto create(BookCreateDto createDto);

    BookDto update(String isbn, BookUpdateDto updateDto);

    void delete(String isbn);
}
