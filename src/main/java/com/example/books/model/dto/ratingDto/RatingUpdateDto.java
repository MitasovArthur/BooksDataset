package com.example.books.model.dto.ratingDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Data to update a rating")
public class RatingUpdateDto {

    @Schema(description = "New score (0 to 10)", example = "9")
    @NotNull
    @Min(0)
    @Max(10)
    private Integer score;
}
