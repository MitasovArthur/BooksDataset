package com.example.books.service;

import com.example.books.model.dto.AuthorDto;
import java.util.List;

public interface AuthorService {
    List<AuthorDto> getAll();

    AuthorDto getById(Long id);

    AuthorDto create(AuthorDto dto);

    AuthorDto update(Long id, AuthorDto dto);

    void delete(Long Id);
}
