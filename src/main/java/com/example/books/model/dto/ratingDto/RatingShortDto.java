package com.example.books.model.dto.ratingDto;

import com.example.books.model.dto.userDto.UserDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RatingShortDto {
    private Long id;
    private Integer score;
    private UserDto user;
}
