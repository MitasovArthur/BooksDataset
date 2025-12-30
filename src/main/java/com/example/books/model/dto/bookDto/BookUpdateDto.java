package com.example.books.model.dto.bookDto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "Data for updating book")
public class BookUpdateDto {

    @Schema(description = "New title of the book", example = "The Clean Coder")
    private String bookTitle;

    @Schema(description = "New year of publication", example = "2011")
    private Integer yearOfPublication;

    @Schema(description = "New publisher Id", example = "2")
    private Long publisherId;

    @Schema(description = "New list of authors", example = "[2, 3]")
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
