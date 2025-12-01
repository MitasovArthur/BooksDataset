package com.example.books.model.dto.shortDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PublisherShortDto {
    private Long publisherId;
    private String publisherName;
}
