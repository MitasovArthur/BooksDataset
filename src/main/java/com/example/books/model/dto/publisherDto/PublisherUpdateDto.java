package com.example.books.model.dto.publisherDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Data to update publisher")
public class PublisherUpdateDto {

    @Schema(description = "New name for the publisher", example = "Manning Publications")
    @NotBlank
    private String publisherName;
}
