package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.RatingDto;
import com.example.books.model.dto.shortDto.BookShortDto;
import com.example.books.model.dto.shortDto.UserShortDto;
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
    void getRatingsByBook_ShouldFilterCorrectly() {
        String targetIsbn = "123";
        BookEntity book1 = new BookEntity();
        book1.setIsbn(targetIsbn);
        BookEntity book2 = new BookEntity();
        book2.setIsbn("OTHER");

        RatingEntity ratingEntity1 = new RatingEntity();
        ratingEntity1.setBook(book1);
        RatingEntity ratingEntity2 = new RatingEntity();
        ratingEntity2.setBook(book2);

        when(ratingRepository.findAll()).thenReturn(List.of(ratingEntity1, ratingEntity2));
        when(modelMapper.map(ratingEntity1, RatingDto.class)).thenReturn(new RatingDto());

        List<RatingDto> result = ratingService.getRatingsByBook(targetIsbn);

        assertEquals(1, result.size());
        verify(modelMapper).map(ratingEntity1, RatingDto.class);
        verify(modelMapper, never()).map(ratingEntity2, RatingDto.class);
    }

    @Test
    void create_ShouldSave_WhenUserAndBookExist() {
        RatingDto inputDto = new RatingDto();
        inputDto.setScore(10);

        BookShortDto bookShortDto = new BookShortDto();
        bookShortDto.setIsbn("123");
        UserShortDto userShortDto = new UserShortDto();
        userShortDto.setUserId(1L);

        inputDto.setBook(bookShortDto);
        inputDto.setUser(userShortDto);

        BookEntity bookEntity = new BookEntity();
        UserEntity userEntity = new UserEntity();
        RatingEntity savedEntity = new RatingEntity();
        savedEntity.setScore(10);

        when(bookRepository.findById("123")).thenReturn(Optional.of(bookEntity));
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(ratingRepository.save(any(RatingEntity.class))).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, RatingDto.class)).thenReturn(inputDto);

        RatingDto result = ratingService.create(inputDto);

        assertNotNull(result);
        assertEquals(10, result.getScore());
        verify(ratingRepository).save(any(RatingEntity.class));
    }

    @Test
    void create_ShouldThrow_WhenBookNotFound() {
        RatingDto ratingDto = new RatingDto();
        BookShortDto bookShortDto = new BookShortDto();
        bookShortDto.setIsbn("999");
        UserShortDto userShortDto = new UserShortDto();
        userShortDto.setUserId(1L);

        ratingDto.setBook(bookShortDto);
        ratingDto.setUser(userShortDto);

        when(bookRepository.findById("999")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> ratingService.create(ratingDto));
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
