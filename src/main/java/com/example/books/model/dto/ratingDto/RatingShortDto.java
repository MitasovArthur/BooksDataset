package com.example.books.model.dto.ratingDto;

import com.example.books.model.dto.userDto.UserDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Short rating information")
public class RatingShortDto {

    @Schema(description = "Rating ID", example = "101")
    private Long id;

    @Schema(description = "Score", example = "8")
    private Integer score;

    @Schema(description = "User details")
    private UserDto user;
}
