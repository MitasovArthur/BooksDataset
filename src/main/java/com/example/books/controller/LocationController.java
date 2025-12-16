package com.example.books.controller;

import com.example.books.model.dto.locationDto.LocationDto;
import com.example.books.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping
    public Page<LocationDto> getAll(@PageableDefault(size = 20, sort = "value") Pageable pageable) {
        return locationService.getAll(pageable);
    }
}
