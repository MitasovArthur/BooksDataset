package com.example.books.service;

import com.example.books.model.dto.PublisherDto;
import java.util.List;

public interface PublisherService {
    List<PublisherDto> getAll();

    PublisherDto getById(Long id);

    PublisherDto create(PublisherDto dto);

    PublisherDto update(Long id, PublisherDto dto);

    void delete(Long id);
}
