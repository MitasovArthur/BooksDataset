package com.example.books.model.dto.bookDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class BookCreateDto {
    @NotBlank(message = "ISBN is required")
    private String isbn;

    @NotBlank(message = "Title is required")
    private String bookTitle;

    private Integer yearOfPublication;

    @NotNull(message = "Publisher ID is required")
    private Long publisherId;

    @NotEmpty(message = "At least one author is required")
    private List<Long> authorIds;

    private String imageUrlS;
    private String imageUrlM;
    private String imageUrlL;
}
