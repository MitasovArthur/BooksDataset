package com.example.books.model.dto.userDto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import lombok.Data;

@Data
@Schema(description = "Data for updating user")
public class UserUpdateDto {
    @Schema(description = "New user age", example = "24")
    private Long userAge;

    @Schema(description = "New list of locations associated with the user")
    private Set<String> locations;
}
