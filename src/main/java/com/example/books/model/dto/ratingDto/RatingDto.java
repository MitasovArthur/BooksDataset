package com.example.books.model.dto.ratingDto;

import com.example.books.model.dto.bookDto.BookShortDto;
import com.example.books.model.dto.userDto.UserShortDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RatingDto {
    private Long id;
    private Integer score;

    private UserShortDto user;
    private BookShortDto book;
}
