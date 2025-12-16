package com.example.books.controller;

import com.example.books.model.dto.authorDto.AuthorCreateDto;
import com.example.books.model.dto.authorDto.AuthorDto;
import com.example.books.model.dto.authorDto.AuthorUpdateDto;
import com.example.books.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/authors")
public class AuthorController {
    private final AuthorService authorService;

    @GetMapping
    public Page<AuthorDto> getAllAuthors(
            @PageableDefault(size = 20, sort = "authorName") Pageable pageable) {
        return authorService.getAll(pageable);
    }

    @GetMapping("/{id}")
    public AuthorDto getById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @PostMapping
    public AuthorDto create(@Valid @RequestBody AuthorCreateDto dto) {
        return authorService.create(dto);
    }

    @PutMapping("/{id}")
    public AuthorDto update(@PathVariable Long id, @Valid @RequestBody AuthorUpdateDto dto) {
        return authorService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        authorService.delete(id);
    }
}
