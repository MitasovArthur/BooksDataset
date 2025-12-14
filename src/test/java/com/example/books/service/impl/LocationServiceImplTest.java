package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.repository.LocationRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class LocationServiceImplTest {

    @Mock private LocationRepository locationRepository;

    @Mock private ModelMapper modelMapper;

    @InjectMocks private LocationServiceImpl locationService;

    @Test
    void getAll_ShouldReturnPageOfDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        LocationEntity entity = new LocationEntity(1L, "London");
        Page<LocationEntity> page = new PageImpl<>(List.of(entity));
        LocationDto dto = new LocationDto();
        dto.setValue("London");

        when(locationRepository.findAll(pageable)).thenReturn(page);
        when(modelMapper.map(entity, LocationDto.class)).thenReturn(dto);

        Page<LocationDto> result = locationService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("London", result.getContent().get(0).getValue());
        verify(locationRepository).findAll(pageable);
    }

    @Test
    void findOrCreateEntity_ShouldReturnExisting_WhenFound() {
        String value = "Paris";
        LocationEntity existingEntity = new LocationEntity(10L, value);

        when(locationRepository.findByValue(value)).thenReturn(Optional.of(existingEntity));

        LocationEntity result = locationService.findOrCreateEntity(value);

        assertEquals(existingEntity, result);
        assertEquals(10L, result.getLocationId());

        verify(locationRepository, never()).save(any());
    }

    @Test
    void findOrCreateEntity_ShouldCreateAndSave_WhenNotFound() {
        String value = "Tokyo";
        LocationEntity savedEntity = new LocationEntity(20L, value);

        when(locationRepository.findByValue(value)).thenReturn(Optional.empty());
        when(locationRepository.save(any(LocationEntity.class))).thenReturn(savedEntity);

        LocationEntity result = locationService.findOrCreateEntity(value);

        assertEquals(savedEntity, result);
        assertEquals(20L, result.getLocationId());

        verify(locationRepository).save(any(LocationEntity.class));
    }
}
