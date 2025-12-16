package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.locationDto.LocationDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.repository.LocationRepository;
import java.util.Collection;
import java.util.List;
import java.util.Set;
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
    void findOrCreateAll_ShouldHandleMixedCase() {
        Set<String> inputValues = Set.of("London", "Paris");

        LocationEntity existingLondon = new LocationEntity(1L, "London");
        LocationEntity newParis = new LocationEntity(2L, "Paris");

        when(locationRepository.findAllByValueIn(inputValues))
                .thenReturn(new java.util.ArrayList<>(List.of(existingLondon)));
        when(locationRepository.saveAll(anyList())).thenReturn(List.of(newParis));

        Set<LocationEntity> result = locationService.findOrCreateAll(inputValues);

        assertEquals(2, result.size());
        assertTrue(result.contains(existingLondon));
        assertTrue(result.contains(newParis));

        verify(locationRepository).findAllByValueIn(inputValues);
        verify(locationRepository)
                .saveAll(
                        argThat(
                                list -> {
                                    if (list instanceof Collection) {
                                        return ((Collection<?>) list).size() == 1;
                                    }
                                    return false;
                                }));
    }

    @Test
    void findOrCreateAll_ShouldReturnEmpty_WhenInputNull() {
        Set<LocationEntity> result = locationService.findOrCreateAll(null);
        assertTrue(result.isEmpty());
        verifyNoInteractions(locationRepository);
    }
}
