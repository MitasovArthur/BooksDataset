package com.example.books.model.dto.publisherDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Data to create a new publisher")
public class PublisherCreateDto {

    @Schema(description = "Name of the new publisher", example = "O'Reilly Media")
    @NotBlank
    private String publisherName;
}
