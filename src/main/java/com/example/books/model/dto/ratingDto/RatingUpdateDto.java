package com.example.books.model.dto.ratingDto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RatingUpdateDto {
    @NotNull
    @Min(0)
    @Max(10)
    private Integer score;
}
