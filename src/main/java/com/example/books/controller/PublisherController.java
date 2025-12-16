package com.example.books.controller;

import com.example.books.model.dto.publisherDto.PublisherCreateDto;
import com.example.books.model.dto.publisherDto.PublisherDto;
import com.example.books.model.dto.publisherDto.PublisherUpdateDto;
import com.example.books.service.PublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/publishers")
public class PublisherController {
    private final PublisherService publisherService;

    @GetMapping
    public Page<PublisherDto> getAll(
            @PageableDefault(size = 20, sort = "publisherName") Pageable pageable) {
        return publisherService.getAll(pageable);
    }

    @GetMapping("/{id}")
    public PublisherDto getById(@PathVariable Long id) {
        return publisherService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublisherDto create(@Valid @RequestBody PublisherCreateDto dto) {
        return publisherService.create(dto);
    }

    @PutMapping("/{id}")
    public PublisherDto update(@PathVariable Long id, @Valid @RequestBody PublisherUpdateDto dto) {
        return publisherService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        publisherService.delete(id);
    }
}
