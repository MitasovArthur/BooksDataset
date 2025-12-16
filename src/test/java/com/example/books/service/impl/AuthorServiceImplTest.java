package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.authorDto.AuthorCreateDto;
import com.example.books.model.dto.authorDto.AuthorDto;
import com.example.books.model.dto.authorDto.AuthorUpdateDto;
import com.example.books.model.entity.AuthorEntity;
import com.example.books.repository.AuthorRepository;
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
class AuthorServiceImplTest {

    @Mock private AuthorRepository authorRepository;

    @Mock private ModelMapper modelMapper;

    @InjectMocks private AuthorServiceImpl authorService;

    @Test
    void getAll_ShouldReturnPageOfDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        AuthorEntity entity = new AuthorEntity(1L, "King", null);
        Page<AuthorEntity> page = new PageImpl<>(List.of(entity));
        AuthorDto dto = new AuthorDto();
        dto.setAuthorName("King");

        when(authorRepository.findAll(pageable)).thenReturn(page);
        when(modelMapper.map(entity, AuthorDto.class)).thenReturn(dto);

        Page<AuthorDto> result = authorService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("King", result.getContent().get(0).getAuthorName());
        verify(authorRepository).findAll(pageable);
    }

    @Test
    void getById_ShouldReturnDto_WhenFound() {
        Long id = 1L;
        AuthorEntity entity = new AuthorEntity(id, "Rowling", null);
        AuthorDto expectedDto = new AuthorDto();
        expectedDto.setAuthorName("Rowling");

        when(authorRepository.findById(id)).thenReturn(Optional.of(entity));
        when(modelMapper.map(entity, AuthorDto.class)).thenReturn(expectedDto);

        AuthorDto result = authorService.getById(id);

        assertEquals("Rowling", result.getAuthorName());
    }

    @Test
    void getById_ShouldThrowException_WhenNotFound() {
        Long id = 999L;
        when(authorRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> authorService.getById(id));

        verifyNoInteractions(modelMapper);
    }

    @Test
    void create_ShouldSaveAndReturnDto() {
        AuthorCreateDto inputDto = new AuthorCreateDto();
        inputDto.setAuthorName("Orwell");

        AuthorEntity mappedEntity = new AuthorEntity();
        mappedEntity.setAuthorName("Orwell");

        AuthorEntity savedEntity = new AuthorEntity(10L, "Orwell", null);

        AuthorDto resultDto = new AuthorDto();
        resultDto.setAuthorId(10L);
        resultDto.setAuthorName("Orwell");

        when(modelMapper.map(inputDto, AuthorEntity.class)).thenReturn(mappedEntity);
        when(authorRepository.save(any(AuthorEntity.class))).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, AuthorDto.class)).thenReturn(resultDto);

        AuthorDto result = authorService.create(inputDto);

        assertNotNull(result.getAuthorId());
        assertEquals("Orwell", result.getAuthorName());
        verify(authorRepository).save(mappedEntity);
    }

    @Test
    void update_ShouldUpdateName_WhenExists() {
        Long id = 1L;
        AuthorUpdateDto updateDto = new AuthorUpdateDto();
        updateDto.setAuthorName("New Name");

        AuthorEntity existingEntity = new AuthorEntity(id, "Old Name", null);
        AuthorDto expectedResult = new AuthorDto();
        expectedResult.setAuthorName("New Name");

        when(authorRepository.findById(id)).thenReturn(Optional.of(existingEntity));

        doAnswer(
                        invocation -> {
                            AuthorUpdateDto source = invocation.getArgument(0);
                            AuthorEntity destination = invocation.getArgument(1);
                            destination.setAuthorName(source.getAuthorName());
                            return null;
                        })
                .when(modelMapper)
                .map(any(AuthorUpdateDto.class), any(AuthorEntity.class));

        when(authorRepository.save(existingEntity)).thenReturn(existingEntity);
        when(modelMapper.map(existingEntity, AuthorDto.class)).thenReturn(expectedResult);

        AuthorDto result = authorService.update(id, updateDto);
        assertEquals("New Name", result.getAuthorName());

        verify(modelMapper).map(updateDto, existingEntity);
        verify(authorRepository).save(existingEntity);
    }

    @Test
    void update_ShouldThrow_WhenNotFound() {
        Long id = 999L;
        when(authorRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> authorService.update(id, new AuthorUpdateDto()));

        verify(authorRepository, never()).save(any());
    }

    @Test
    void delete_ShouldCallRepository_WhenExists() {
        Long id = 1L;
        when(authorRepository.existsById(id)).thenReturn(true);

        authorService.delete(id);

        verify(authorRepository).deleteById(id);
    }

    @Test
    void delete_ShouldThrow_WhenNotFound() {
        Long id = 999L;
        when(authorRepository.existsById(id)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> authorService.delete(id));

        verify(authorRepository, never()).deleteById(any());
    }
}
