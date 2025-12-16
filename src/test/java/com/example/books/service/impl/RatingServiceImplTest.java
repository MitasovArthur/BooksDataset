package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.ratingDto.RatingCreateDto;
import com.example.books.model.dto.ratingDto.RatingDto;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.BookRepository;
import com.example.books.repository.RatingRepository;
import com.example.books.repository.UserRepository;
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
class RatingServiceImplTest {

    @Mock private RatingRepository ratingRepository;
    @Mock private BookRepository bookRepository;
    @Mock private UserRepository userRepository;
    @Mock private ModelMapper modelMapper;

    @InjectMocks private RatingServiceImpl ratingService;

    @Test
    void getAll_ShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        RatingEntity ratingEntity = new RatingEntity();
        Page<RatingEntity> page = new PageImpl<>(List.of(ratingEntity));
        RatingDto ratingDto = new RatingDto();

        when(ratingRepository.findAll(pageable)).thenReturn(page);
        when(modelMapper.map(ratingEntity, RatingDto.class)).thenReturn(ratingDto);

        Page<RatingDto> result = ratingService.getAll(pageable);

        assertEquals(1, result.getTotalElements());
        verify(ratingRepository).findAll(pageable);
    }

    @Test
    void getRatingsByBook_ShouldCallRepositoryMethod() {
        String targetIsbn = "123";
        RatingEntity ratingEntity = new RatingEntity();

        when(ratingRepository.findAllByBook_Isbn(targetIsbn)).thenReturn(List.of(ratingEntity));
        when(modelMapper.map(ratingEntity, RatingDto.class)).thenReturn(new RatingDto());

        List<RatingDto> result = ratingService.getRatingsByBook(targetIsbn);

        assertEquals(1, result.size());
        verify(ratingRepository).findAllByBook_Isbn(targetIsbn);
    }

    @Test
    void create_ShouldSave_WhenUserAndBookExistAndNoDuplicate() {
        RatingCreateDto inputDto = new RatingCreateDto();
        inputDto.setUserId(1L);
        inputDto.setBookIsbn("123");
        inputDto.setScore(10);

        UserEntity userEntity = new UserEntity();
        BookEntity bookEntity = new BookEntity();
        RatingEntity savedEntity = new RatingEntity();

        RatingDto resultDto = new RatingDto();
        resultDto.setScore(10);

        when(ratingRepository.existsByUser_UserIdAndBook_Isbn(1L, "123")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(bookRepository.findById("123")).thenReturn(Optional.of(bookEntity));
        when(ratingRepository.save(any(RatingEntity.class))).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, RatingDto.class)).thenReturn(resultDto);

        RatingDto result = ratingService.create(inputDto);

        assertNotNull(result);
        assertEquals(10, result.getScore());
        verify(ratingRepository).save(any(RatingEntity.class));
    }

    @Test
    void create_ShouldThrow_WhenBookNotFound() {
        RatingCreateDto inputDto = new RatingCreateDto();
        inputDto.setUserId(1L);
        inputDto.setBookIsbn("999");
        inputDto.setScore(5);

        when(ratingRepository.existsByUser_UserIdAndBook_Isbn(1L, "999")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(new UserEntity()));
        when(bookRepository.findById("999")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> ratingService.create(inputDto));
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void delete_ShouldCallRepo_WhenExists() {
        Long id = 1L;
        when(ratingRepository.existsById(id)).thenReturn(true);
        ratingService.delete(id);
        verify(ratingRepository).deleteById(id);
    }

    @Test
    void delete_ShouldThrow_WhenNotFound() {
        Long id = 999L;
        when(ratingRepository.existsById(id)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> ratingService.delete(id));
    }
}
