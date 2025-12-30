package com.example.books.model.dto.authorDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Short author information")
public class AuthorShortDto {

    @Schema(description = "Author Id", example = "1")
    private Long authorId;

    @Schema(description = "Author Name", example = "Stephen King")
    private String authorName;
}
