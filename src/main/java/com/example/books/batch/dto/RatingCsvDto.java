package com.example.books.batch.dto;

import lombok.Data;

@Data
public class RatingCsvDto {
    private String userId;
    private String isbn;
    private String rating;
}
