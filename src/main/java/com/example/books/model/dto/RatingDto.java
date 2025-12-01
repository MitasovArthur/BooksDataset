package com.example.books.model.dto;

import com.example.books.model.dto.shortDto.BookShortDto;
import com.example.books.model.dto.shortDto.UserShortDto;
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
