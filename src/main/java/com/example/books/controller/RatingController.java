package com.example.books.controller;

import com.example.books.model.dto.ratingDto.RatingCreateDto;
import com.example.books.model.dto.ratingDto.RatingDto;
import com.example.books.model.dto.ratingDto.RatingUpdateDto;
import com.example.books.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ratings")
@RequiredArgsConstructor
@Tag(name = "Ratings", description = "Operations related to book ratings")
public class RatingController {

    private final RatingService ratingService;

    @Operation(summary = "Get all ratings", description = "Returns a paginated list of all ratings")
    @GetMapping
    public Page<RatingDto> getAll( @ParameterObject @PageableDefault(size = 20, sort = "score") Pageable pageable) {
        return ratingService.getAll(pageable);
    }

    @Operation(
            summary = "Get ratings by Book ISBN",
            description = "Returns a list of ratings for a specific book")
    @GetMapping("/book/{isbn}")
    public List<RatingDto> getByBook(
            @Parameter(description = "ISBN of the book", example = "0000913154") @PathVariable
                    String isbn) {
        return ratingService.getRatingsByBook(isbn);
    }

    @Operation(
            summary = "Get ratings by User ID",
            description = "Returns a list of ratings made by a specific user")
    @GetMapping("/user/{userId}")
    public List<RatingDto> getByUser(
            @Parameter(description = "ID of the user", example = "1") @PathVariable Long userId) {
        return ratingService.getRatingsByUser(userId);
    }

    @Operation(summary = "Add a new rating", description = "User rates a book. Score 0-10")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "Rating created successfully"),
                @ApiResponse(responseCode = "400", description = "Invalid input")
            })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RatingDto create(@Valid @RequestBody RatingCreateDto dto) {
        return ratingService.create(dto);
    }

    @Operation(
            summary = "Update rating score",
            description = "Change the score of an existing rating")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Rating updated successfully"),
                @ApiResponse(responseCode = "404", description = "Rating not found"),
                @ApiResponse(responseCode = "400", description = "Invalid score")
            })
    @PutMapping("/{id}")
    public RatingDto update(
            @Parameter(description = "ID of the rating to update", example = "1") @PathVariable
                    Long id,
            @Valid @RequestBody RatingUpdateDto dto) {
        return ratingService.update(id, dto);
    }

    @Operation(summary = "Delete rating", description = "Removes a rating permanently")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "Rating deleted successfully"),
                @ApiResponse(responseCode = "404", description = "Rating not found")
            })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "ID of the rating to delete", example = "1") @PathVariable
                    Long id) {
        ratingService.delete(id);
    }
}
