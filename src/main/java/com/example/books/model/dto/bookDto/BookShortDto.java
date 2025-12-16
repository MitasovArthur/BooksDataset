package com.example.books.model.dto.bookDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookShortDto {
    private String isbn;
    private String bookTitle;
    private Integer yearOfPublication;
}
