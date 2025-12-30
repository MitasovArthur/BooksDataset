package com.example.books.model.dto.userDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Data;

@Data
@Schema(description = "Data to creating a new user")
public class UserCreateDto {
    @Schema(description = "Unique Id user", example = "152")
    @NotNull
    private Long userId;

    @Schema(description = "User age", example = "34")
    private Long userAge;

    @Schema(description = "List of locations associated with the user")
    private Set<String> locations;
}
