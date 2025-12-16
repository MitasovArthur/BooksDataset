package com.example.books.service;

import com.example.books.model.dto.ratingDto.RatingCreateDto;
import com.example.books.model.dto.ratingDto.RatingDto;
import com.example.books.model.dto.ratingDto.RatingUpdateDto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RatingService {
    Page<RatingDto> getAll(Pageable pageable);

    List<RatingDto> getRatingsByBook(String isbn);

    List<RatingDto> getRatingsByUser(Long userId);

    RatingDto create(RatingCreateDto createDto);

    RatingDto update(Long id, RatingUpdateDto updateDto);

    void delete(Long id);
}
