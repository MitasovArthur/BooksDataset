package com.example.books.model.dto.bookDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Short book information")
public class BookShortDto {

    @Schema(description = "Unique ISBN identifier", example = "0000913154")
    private String isbn;

    @Schema(
            description = "Title of the book",
            example = "The Way Things Work: An Illustrated Encyclopedia of Technology")
    private String bookTitle;

    @Schema(description = "Year of publication", example = "1967")
    private Integer yearOfPublication;
}
