package com.example.books.model.dto.ratingDto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RatingCreateDto {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Book ISBN is required")
    private String bookIsbn;

    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be at least 0")
    @Max(value = 10, message = "Score must be at most 10")
    private Integer score;
}
