package com.example.books.service;

import com.example.books.model.dto.authorDto.AuthorCreateDto;
import com.example.books.model.dto.authorDto.AuthorDto;
import com.example.books.model.dto.authorDto.AuthorUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuthorService {
    Page<AuthorDto> getAll(Pageable pageable);

    AuthorDto getById(Long id);

    AuthorDto create(AuthorCreateDto createDto);

    AuthorDto update(Long id, AuthorUpdateDto updateDto);

    void delete(Long Id);
}
