package com.example.books.model.dto.ratingDto;

import com.example.books.model.dto.bookDto.BookShortDto;
import com.example.books.model.dto.userDto.UserShortDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Full rating details")
public class RatingDto {

    @Schema(description = "Rating ID", example = "101")
    private Long id;

    @Schema(description = "Score given", example = "8")
    private Integer score;

    @Schema(description = "User who gave the rating")
    private UserShortDto user;

    @Schema(description = "Book that was rated")
    private BookShortDto book;
}
