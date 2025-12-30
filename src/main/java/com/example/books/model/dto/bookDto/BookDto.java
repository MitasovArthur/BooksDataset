package com.example.books.model.dto.bookDto;

import com.example.books.model.dto.authorDto.AuthorShortDto;
import com.example.books.model.dto.publisherDto.PublisherShortDto;
import com.example.books.model.dto.ratingDto.RatingShortDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Details about the book")
public class BookDto {

    @Schema(description = "Unique ISBN identifier", example = "0000913154")
    private String isbn;

    @Schema(
            description = "Title of the book",
            example = "The Way Things Work: An Illustrated Encyclopedia of Technology")
    private String bookTitle;

    @Schema(description = "Year of publication", example = "1967")
    private Integer yearOfPublication;

    @Schema(description = "Publisher information")
    private PublisherShortDto publisher;

    @Schema(description = "List of authors")
    private List<AuthorShortDto> authors;

    @Schema(description = "List of user ratings")
    private List<RatingShortDto> ratings;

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
