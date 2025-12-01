package com.example.books.service;

import com.example.books.model.dto.BookDto;
import java.util.List;

public interface BookService {
    List<BookDto> getAll();

    BookDto getById(String isbn);

    BookDto create(BookDto dto);

    BookDto update(String isbn, BookDto dto);

    void delete(String isbn);
}
