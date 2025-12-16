package com.example.books.model.dto.publisherDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PublisherUpdateDto {
    @NotBlank private String publisherName;
}
