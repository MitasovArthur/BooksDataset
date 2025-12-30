package com.example.books.model.dto.publisherDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Details about the publisher")
public class PublisherDto {

    @Schema(description = "Unique publisher Id", example = "55")
    private Long publisherId;

    @Schema(description = "Name of the publisher", example = "O'Reilly Media")
    private String publisherName;
}
