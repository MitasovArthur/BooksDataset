package com.example.books.service;

import com.example.books.model.dto.RatingDto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RatingService {
    Page<RatingDto> getAll(Pageable pageable);

    List<RatingDto> getRatingsByBook(String isbn);

    List<RatingDto> getRatingsByUser(Long userId);

    RatingDto create(RatingDto dto);

    void delete(Long id);
}
