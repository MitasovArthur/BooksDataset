package com.example.books.model.dto.userDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Short user information")
public class UserShortDto {
    @Schema(description = "Unique Id user", example = "152")
    private Long userId;
}
