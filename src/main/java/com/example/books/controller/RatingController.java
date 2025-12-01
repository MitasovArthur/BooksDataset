package com.example.books.controller;

import com.example.books.model.dto.RatingDto;
import com.example.books.service.RatingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {
    private final RatingService ratingService;

    @GetMapping
    public ResponseEntity<List<RatingDto>> getAll() {
        return ResponseEntity.ok(ratingService.getAll());
    }

    @GetMapping("/book/{isbn}")
    public ResponseEntity<List<RatingDto>> getByBook(@PathVariable String isbn) {
        return ResponseEntity.ok(ratingService.getRatingsByBook(isbn));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RatingDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ratingService.getRatingsByUser(userId));
    }

    @PostMapping
    public ResponseEntity<RatingDto> create(@RequestBody RatingDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ratingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
