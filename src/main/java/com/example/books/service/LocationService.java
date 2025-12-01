package com.example.books.service;

import com.example.books.model.dto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import java.util.List;

public interface LocationService {
    List<LocationDto> getAll();

    LocationEntity findOrCreateEntity(String value);
}
