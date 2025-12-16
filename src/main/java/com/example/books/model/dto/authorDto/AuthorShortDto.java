package com.example.books.model.dto.authorDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorShortDto {
    private Long authorId;
    private String authorName;
}
