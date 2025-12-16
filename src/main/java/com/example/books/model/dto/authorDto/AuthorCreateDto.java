package com.example.books.model.dto.authorDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthorCreateDto {
    @NotBlank private String authorName;
}
