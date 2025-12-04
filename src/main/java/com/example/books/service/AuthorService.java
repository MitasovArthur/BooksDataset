package com.example.books.service;

import com.example.books.model.dto.AuthorDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuthorService {
    Page<AuthorDto> getAll(Pageable pageable);

    AuthorDto getById(Long id);

    AuthorDto create(AuthorDto dto);

    AuthorDto update(Long id, AuthorDto dto);

    void delete(Long Id);
}
