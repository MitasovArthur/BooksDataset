package com.example.books.model.dto.authorDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Data for updating author")
public class AuthorUpdateDto {

    @Schema(description = "New full name of the author", example = "Agatha Mary Clarissa Christie")
    @NotBlank
    private String authorName;
}
