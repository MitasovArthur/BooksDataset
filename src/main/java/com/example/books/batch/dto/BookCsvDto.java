package com.example.books.batch.dto;

import lombok.Data;

@Data
public class BookCsvDto {
    private String isbn;
    private String title;
    private String author;
    private String year;
    private String publisher;
    private String urlS;
    private String urlM;
    private String urlL;
}
