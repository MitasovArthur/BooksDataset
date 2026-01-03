package com.example.books.controller;

import com.example.books.model.dto.publisherDto.PublisherCreateDto;
import com.example.books.model.dto.publisherDto.PublisherDto;
import com.example.books.model.dto.publisherDto.PublisherUpdateDto;
import com.example.books.service.PublisherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/publishers")
@Tag(name = "Publishers", description = "Operations related to publishers management")
public class PublisherController {

    private final PublisherService publisherService;

    @Operation(
            summary = "Get all publishers",
            description = "Returns a paginated list of publishers")
    @GetMapping
    public Page<PublisherDto> getAll(@ParameterObject
            @PageableDefault(size = 20, sort = "publisherName") Pageable pageable) {
        return publisherService.getAll(pageable);
    }

    @Operation(summary = "Find publisher by ID", description = "Returns a single publisher details")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Publisher found",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = PublisherDto.class))),
                @ApiResponse(responseCode = "404", description = "Publisher not found")
            })
    @GetMapping("/{id}")
    public PublisherDto getById(
            @Parameter(description = "ID of the publisher", example = "1") @PathVariable Long id) {
        return publisherService.getById(id);
    }

    @Operation(
            summary = "Create a new publisher",
            description = "Adds a new publisher to the database")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "Publisher created successfully"),
                @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublisherDto create(@Valid @RequestBody PublisherCreateDto dto) {
        return publisherService.create(dto);
    }

    @Operation(summary = "Update publisher details", description = "Update publisher name by ID")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Publisher updated successfully"),
                @ApiResponse(responseCode = "404", description = "Publisher not found"),
                @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    @PutMapping("/{id}")
    public PublisherDto update(
            @Parameter(description = "ID of the publisher to update", example = "1") @PathVariable
                    Long id,
            @Valid @RequestBody PublisherUpdateDto dto) {
        return publisherService.update(id, dto);
    }

    @Operation(summary = "Delete publisher", description = "Removes a publisher permanently")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "Publisher deleted successfully"),
                @ApiResponse(responseCode = "404", description = "Publisher not found")
            })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "ID of the publisher to delete", example = "1") @PathVariable
                    Long id) {
        publisherService.delete(id);
    }
}
