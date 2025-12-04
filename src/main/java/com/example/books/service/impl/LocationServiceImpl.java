package com.example.books.service.impl;

import com.example.books.model.dto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.repository.LocationRepository;
import com.example.books.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;
    private final ModelMapper modelMapper;

    @Override
    public Page<LocationDto> getAll(Pageable pageable) {
        Page<LocationEntity> locationPage = locationRepository.findAll(pageable);
        return locationPage.map(entity -> modelMapper.map(entity, LocationDto.class));
    }

    @Override
    @Transactional
    public LocationEntity findOrCreateEntity(String value) {
        return locationRepository
                .findByValue(value)
                .orElseGet(
                        () -> {
                            LocationEntity newLoc = new LocationEntity();
                            newLoc.setValue(value);
                            return locationRepository.save(newLoc);
                        });
    }
}
