package com.example.books.model.dto.bookDto;

import com.example.books.model.dto.authorDto.AuthorShortDto;
import com.example.books.model.dto.publisherDto.PublisherShortDto;
import com.example.books.model.dto.ratingDto.RatingShortDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDto {
    private String isbn;
    private String bookTitle;
    private Integer yearOfPublication;

    private PublisherShortDto publisher;
    private List<AuthorShortDto> authors;
    private List<RatingShortDto> ratings;

    private String imageUrlS;
    private String imageUrlM;
    private String imageUrlL;
}
