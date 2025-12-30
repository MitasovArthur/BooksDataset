package com.example.books.model.dto.userDto;

import com.example.books.model.dto.locationDto.LocationDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Details about the user")
public class UserDto {
    @Schema(description = "Unique user Id", example = "152")
    private Long userId;

    @Schema(description = "User age", example = "34")
    private Long userAge;

    @Schema(description = "List of locations associated with the user")
    private Set<LocationDto> locationTags;
}
