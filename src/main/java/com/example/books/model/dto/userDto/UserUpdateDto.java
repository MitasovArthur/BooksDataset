package com.example.books.model.dto.userDto;

import java.util.Set;
import lombok.Data;

@Data
public class UserUpdateDto {
    private Long userAge;
    private Set<String> locations;
}
