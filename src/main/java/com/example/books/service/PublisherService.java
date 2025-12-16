package com.example.books.service;

import com.example.books.model.dto.publisherDto.PublisherCreateDto;
import com.example.books.model.dto.publisherDto.PublisherDto;
import com.example.books.model.dto.publisherDto.PublisherUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PublisherService {
    Page<PublisherDto> getAll(Pageable pageable);

    PublisherDto getById(Long id);

    PublisherDto create(PublisherCreateDto createDto);

    PublisherDto update(Long id, PublisherUpdateDto updateDto);

    void delete(Long id);
}
