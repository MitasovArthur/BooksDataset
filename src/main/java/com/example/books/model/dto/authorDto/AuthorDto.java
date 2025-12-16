package com.example.books.model.dto.authorDto;

import com.example.books.model.dto.bookDto.BookShortDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorDto {
    private Long authorId;
    private String authorName;
    private List<BookShortDto> books;
}
