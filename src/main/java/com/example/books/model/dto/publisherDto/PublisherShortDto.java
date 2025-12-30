package com.example.books.model.dto.publisherDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Short publisher information")
public class PublisherShortDto {
    @Schema(description = "Publisher Id", example = "1")
    private Long publisherId;

    @Schema(description = "Publisher name", example = "Oxford University Press")
    private String publisherName;
}
