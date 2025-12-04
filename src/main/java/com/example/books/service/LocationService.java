package com.example.books.service;

import com.example.books.model.dto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LocationService {
    Page<LocationDto> getAll(Pageable pageable);

    LocationEntity findOrCreateEntity(String value);
}
