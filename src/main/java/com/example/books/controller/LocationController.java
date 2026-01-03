package com.example.books.controller;

import com.example.books.model.dto.locationDto.LocationDto;
import com.example.books.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Locations", description = "Directory of available locations (Read-only)")
public class LocationController {

    private final LocationService locationService;

    @Operation(
            summary = "Get all locations",
            description = "Returns a paginated list of locations (cities/countries)")
    @ApiResponse(
            responseCode = "200",
            description = "Successful operation",
            content =
                    @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LocationDto.class)))
    @GetMapping
    public Page<LocationDto> getAll(@ParameterObject @PageableDefault(size = 20, sort = "value") Pageable pageable) {
        return locationService.getAll(pageable);
    }
}
