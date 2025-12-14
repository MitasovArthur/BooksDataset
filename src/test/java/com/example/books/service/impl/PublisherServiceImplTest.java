package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.PublisherDto;
import com.example.books.model.entity.PublisherEntity;
import com.example.books.repository.PublisherRepository;
import jakarta.persistence.EntityNotFoundException;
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
class PublisherServiceImplTest {

    @Mock private PublisherRepository publisherRepository;

    @Mock private ModelMapper modelMapper;

    @InjectMocks private PublisherServiceImpl publisherService;

    @Test
    void getAll_ShouldReturnPageOfDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        PublisherEntity entity = new PublisherEntity(1L, "HarperCollins", null);
        Page<PublisherEntity> page = new PageImpl<>(List.of(entity));
        PublisherDto dto = new PublisherDto();
        dto.setPublisherName("HarperCollins");

        when(publisherRepository.findAll(pageable)).thenReturn(page);
        when(modelMapper.map(entity, PublisherDto.class)).thenReturn(dto);

        Page<PublisherDto> result = publisherService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("HarperCollins", result.getContent().get(0).getPublisherName());
        verify(publisherRepository).findAll(pageable);
    }

    @Test
    void getById_ShouldReturnDto_WhenFound() {
        Long id = 1L;
        PublisherEntity entity = new PublisherEntity(id, "Penguin", null);
        PublisherDto expectedDto = new PublisherDto();
        expectedDto.setPublisherName("Penguin");

        when(publisherRepository.findById(id)).thenReturn(Optional.of(entity));
        when(modelMapper.map(entity, PublisherDto.class)).thenReturn(expectedDto);

        PublisherDto result = publisherService.getById(id);

        assertNotNull(result);
        assertEquals("Penguin", result.getPublisherName());
    }

    @Test
    void getById_ShouldThrow_WhenNotFound() {
        Long id = 999L;
        when(publisherRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> publisherService.getById(id));
        verifyNoInteractions(modelMapper);
    }

    @Test
    void create_ShouldSaveAndReturnDto() {
        PublisherDto inputDto = new PublisherDto();
        inputDto.setPublisherName("O'Reilly");

        PublisherEntity mappedEntity = new PublisherEntity();
        mappedEntity.setPublisherName("O'Reilly");

        PublisherEntity savedEntity = new PublisherEntity(10L, "O'Reilly", null);
        PublisherDto resultDto = new PublisherDto();
        resultDto.setPublisherId(10L);
        resultDto.setPublisherName("O'Reilly");

        when(modelMapper.map(inputDto, PublisherEntity.class)).thenReturn(mappedEntity);
        when(publisherRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, PublisherDto.class)).thenReturn(resultDto);

        PublisherDto result = publisherService.create(inputDto);

        assertNotNull(result.getPublisherId());
        assertEquals("O'Reilly", result.getPublisherName());
        verify(publisherRepository).save(mappedEntity);
    }

    @Test
    void update_ShouldUpdateName_WhenFound() {
        Long id = 1L;
        PublisherDto updateDto = new PublisherDto();
        updateDto.setPublisherName("Updated Name");

        PublisherEntity existingEntity = new PublisherEntity(id, "Old Name", null);
        PublisherEntity updatedEntity = new PublisherEntity(id, "Updated Name", null);

        when(publisherRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(publisherRepository.save(existingEntity)).thenReturn(updatedEntity);
        when(modelMapper.map(updatedEntity, PublisherDto.class)).thenReturn(updateDto);

        publisherService.update(id, updateDto);

        assertEquals("Updated Name", existingEntity.getPublisherName());
        verify(publisherRepository).save(existingEntity);
    }

    @Test
    void update_ShouldThrow_WhenNotFound() {
        Long id = 999L;
        when(publisherRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> publisherService.update(id, new PublisherDto()));

        verify(publisherRepository, never()).save(any());
    }

    @Test
    void delete_ShouldCallRepository_WhenExists() {
        Long id = 1L;
        when(publisherRepository.existsById(id)).thenReturn(true);

        publisherService.delete(id);

        verify(publisherRepository).deleteById(id);
    }

    @Test
    void delete_ShouldThrow_WhenNotFound() {
        Long id = 999L;
        when(publisherRepository.existsById(id)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> publisherService.delete(id));
        verify(publisherRepository, never()).deleteById(any());
    }
}
