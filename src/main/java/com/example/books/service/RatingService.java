package com.example.books.service;

import com.example.books.model.dto.RatingDto;
import java.util.List;

public interface RatingService {
    List<RatingDto> getAll();

    List<RatingDto> getRatingsByBook(String isbn);

    List<RatingDto> getRatingsByUser(Long userId);

    RatingDto create(RatingDto dto);

    void delete(Long id);
}
