package com.example.books.service;

import com.example.books.model.dto.PublisherDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PublisherService {
    Page<PublisherDto> getAll(Pageable pageable);

    PublisherDto getById(Long id);

    PublisherDto create(PublisherDto dto);

    PublisherDto update(Long id, PublisherDto dto);

    void delete(Long id);
}
