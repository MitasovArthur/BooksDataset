package com.example.books.model.dto.publisherDto;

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
