package com.example.books.model.dto.authorDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Data to create a new author")
public class AuthorCreateDto {

    @Schema(description = "Full name of the author", example = "Agatha Christie")
    @NotBlank
    private String authorName;
}
