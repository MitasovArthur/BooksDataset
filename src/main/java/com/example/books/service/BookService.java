package com.example.books.service;

import com.example.books.model.dto.BookDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {
    Page<BookDto> getAll(Pageable pageable);

    BookDto getById(String isbn);

    BookDto create(BookDto dto);

    BookDto update(String isbn, BookDto dto);

    void delete(String isbn);
}
