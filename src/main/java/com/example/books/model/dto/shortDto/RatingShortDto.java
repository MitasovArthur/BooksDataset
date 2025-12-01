package com.example.books.model.dto.shortDto;

import com.example.books.model.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RatingShortDto {
    private Long id;
    private Integer score;
    private UserEntity user;
}
