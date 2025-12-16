package com.example.books.controller;

import com.example.books.model.dto.ratingDto.RatingCreateDto;
import com.example.books.model.dto.ratingDto.RatingDto;
import com.example.books.model.dto.ratingDto.RatingUpdateDto;
import com.example.books.service.RatingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ratings")
@RequiredArgsConstructor
public class RatingController {
    private final RatingService ratingService;

    @GetMapping
    public Page<RatingDto> getAll(@PageableDefault(size = 20, sort = "score") Pageable pageable) {
        return ratingService.getAll(pageable);
    }

    @GetMapping("/book/{isbn}")
    public List<RatingDto> getByBook(@PathVariable String isbn) {
        return ratingService.getRatingsByBook(isbn);
    }

    @GetMapping("/user/{userId}")
    public List<RatingDto> getByUser(@PathVariable Long userId) {
        return ratingService.getRatingsByUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RatingDto create(@Valid @RequestBody RatingCreateDto dto) {
        return ratingService.create(dto);
    }

    @PutMapping("/{id}")
    public RatingDto update(@PathVariable Long id, @Valid @RequestBody RatingUpdateDto dto) {
        return ratingService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ratingService.delete(id);
    }
}
