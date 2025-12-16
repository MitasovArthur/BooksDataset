package com.example.books.model.dto.userDto;

import com.example.books.model.dto.locationDto.LocationDto;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private Long userId;
    private Long userAge;
    private Set<LocationDto> locationTags;
}
