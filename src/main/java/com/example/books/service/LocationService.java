package com.example.books.service;

import com.example.books.model.dto.locationDto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LocationService {
    Page<LocationDto> getAll(Pageable pageable);

    Set<LocationEntity> findOrCreateAll(Set<String> values);
}
