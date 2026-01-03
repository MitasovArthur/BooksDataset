package com.example.books.controller;

import com.example.books.model.dto.authorDto.AuthorCreateDto;
import com.example.books.model.dto.authorDto.AuthorDto;
import com.example.books.model.dto.authorDto.AuthorUpdateDto;
import com.example.books.service.AuthorService;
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
@RequestMapping("/api/v1/authors")
@Tag(name = "Authors", description = "Operations related to authors management")
public class AuthorController {

    private final AuthorService authorService;

    @Operation(summary = "Get all authors", description = "Returns a paginated list of authors")
    @GetMapping
    public Page<AuthorDto> getAllAuthors( @ParameterObject
            @PageableDefault(size = 20, sort = "authorName") Pageable pageable) {
        return authorService.getAll(pageable);
    }

    @Operation(
            summary = "Find author by ID",
            description = "Returns a single author details with their books")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Author found",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = AuthorDto.class))),
                @ApiResponse(responseCode = "404", description = "Author not found")
            })
    @GetMapping("/{id}")
    public AuthorDto getById(
            @Parameter(description = "ID of the author", example = "1") @PathVariable Long id) {
        return authorService.getById(id);
    }

    @Operation(summary = "Create a new author", description = "Adds a new author to the database")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "Author created successfully"),
                @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorDto create(@Valid @RequestBody AuthorCreateDto dto) {
        return authorService.create(dto);
    }

    @Operation(summary = "Update author details", description = "Update author name by ID")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Author updated successfully"),
                @ApiResponse(responseCode = "404", description = "Author not found"),
                @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    @PutMapping("/{id}")
    public AuthorDto update(
            @Parameter(description = "ID of the author to update", example = "1") @PathVariable
                    Long id,
            @Valid @RequestBody AuthorUpdateDto dto) {
        return authorService.update(id, dto);
    }

    @Operation(summary = "Delete author", description = "Removes an author permanently")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "Author deleted successfully"),
                @ApiResponse(responseCode = "404", description = "Author not found")
            })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "ID of the author to delete", example = "1") @PathVariable
                    Long id) {
        authorService.delete(id);
    }
}
