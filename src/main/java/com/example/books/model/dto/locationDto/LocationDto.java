package com.example.books.model.dto.locationDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Location information")
public class LocationDto {

    @Schema(description = "Unique location Id", example = "10")
    private Long locationId;

    @Schema(description = "Location name (City, Country)", example = "New York, USA")
    private String value;
}
