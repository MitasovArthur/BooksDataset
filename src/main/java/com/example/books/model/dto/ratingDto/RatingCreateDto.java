package com.example.books.model.dto.ratingDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Data to add a new rating")
public class RatingCreateDto {

    @Schema(description = "ID of the user who rates the book", example = "1")
    @NotNull(message = "User ID is required")
    private Long userId;

    @Schema(description = "ISBN of the book being rated", example = "978-0134685991")
    @NotBlank(message = "Book ISBN is required")
    private String bookIsbn;

    @Schema(description = "Score (0 to 10)", example = "8")
    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be at least 0")
    @Max(value = 10, message = "Score must be at most 10")
    private Integer score;
}
