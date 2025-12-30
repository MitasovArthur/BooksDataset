package com.example.books.model.dto.authorDto;

import com.example.books.model.dto.bookDto.BookShortDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Details about the author")
public class AuthorDto {

    @Schema(description = "Unique author Id", example = "1")
    private Long authorId;

    @Schema(description = "Full name of the author", example = "Stephen King")
    private String authorName;

    @Schema(description = "List of books written by this author")
    private List<BookShortDto> books;
}
