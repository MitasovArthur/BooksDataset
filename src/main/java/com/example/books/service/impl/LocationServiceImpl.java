package com.example.books.service.impl;

import com.example.books.model.dto.locationDto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.repository.LocationRepository;
import com.example.books.service.LocationService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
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
    public Set<LocationEntity> findOrCreateAll(Set<String> values) {
        if (values == null || values.isEmpty()) {
            return new HashSet<>();
        }

        List<LocationEntity> existing = locationRepository.findAllByValueIn(values);
        Set<String> existingNames =
                existing.stream().map(LocationEntity::getValue).collect(Collectors.toSet());

        List<LocationEntity> newEntities =
                values.stream()
                        .filter(val -> !existingNames.contains(val))
                        .map(
                                val -> {
                                    LocationEntity loc = new LocationEntity();
                                    loc.setValue(val);
                                    return loc;
                                })
                        .collect(Collectors.toList());

        if (!newEntities.isEmpty()) {
            List<LocationEntity> savedNew = locationRepository.saveAll(newEntities);
            existing.addAll(savedNew);
        }

        return new HashSet<>(existing);
    }
}
