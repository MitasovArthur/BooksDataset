package com.example.books.model.dto.bookDto;

import java.util.List;
import lombok.Data;

@Data
public class BookUpdateDto {
    private String bookTitle;
    private Integer yearOfPublication;
    private Long publisherId;
    private List<Long> authorIds;

    private String imageUrlS;
    private String imageUrlM;
    private String imageUrlL;
}
