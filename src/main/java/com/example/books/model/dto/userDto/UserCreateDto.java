package com.example.books.model.dto.userDto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Data;

@Data
public class UserCreateDto {
    @NotNull private Long userId;
    private Long userAge;
    private Set<String> locations;
}
