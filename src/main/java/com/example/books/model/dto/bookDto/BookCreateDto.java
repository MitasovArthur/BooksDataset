package com.example.books.model.dto.bookDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "Data for creating a new book")
public class BookCreateDto {

    @Schema(description = "Unique ISBN identifier", example = "0000913154")
    @NotBlank(message = "ISBN is required")
    private String isbn;

    @Schema(
            description = "Title of the book",
            example = "The Way Things Work: An Illustrated Encyclopedia of Technology")
    @NotBlank(message = "Title is required")
    private String bookTitle;

    @Schema(description = "Year of publication", example = "1967")
    private Integer yearOfPublication;

    @Schema(description = "Publisher Id", example = "1")
    @NotNull(message = "Publisher ID is required")
    private Long publisherId;

    @Schema(description = "List of authors", example = "[1, 5]")
    @NotEmpty(message = "At least one author is required")
    private List<Long> authorIds;

    @Schema(
            description = "Small cover image URL",
            example = "http://images.amazon.com/images/P/0134685991.01.THUMBZZZ.jpg")
    private String imageUrlS;

    @Schema(
            description = "Medium cover image URL",
            example = "http://images.amazon.com/images/P/0134685991.01.MZZZZZZZ.jpg")
    private String imageUrlM;

    @Schema(
            description = "Large cover image URL",
            example = "http://images.amazon.com/images/P/0134685991.01.LZZZZZZZ.jpg")
    private String imageUrlL;
}
