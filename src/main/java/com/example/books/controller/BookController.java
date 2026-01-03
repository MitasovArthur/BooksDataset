package com.example.books.controller;

import com.example.books.model.dto.bookDto.BookCreateDto;
import com.example.books.model.dto.bookDto.BookDto;
import com.example.books.model.dto.bookDto.BookUpdateDto;
import com.example.books.service.BookService;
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
@RequestMapping("/api/v1/books")
@Tag(name = "Books", description = "Operations related to books management")
public class BookController {

    private final BookService bookService;

    @Operation(
            summary = "Get all books",
            description = "Returns a paginated list of available books")
    @GetMapping
    public Page<BookDto> getAll(@ParameterObject @PageableDefault(size = 20, sort = "bookTitle") Pageable pageable) {
        return bookService.getAll(pageable);
    }

    @Operation(summary = "Find book by ISBN", description = "Returns a single book details")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Book found",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = BookDto.class))),
                @ApiResponse(responseCode = "404", description = "Book not found")
            })
    @GetMapping("/{isbn}")
    public BookDto getById(
            @Parameter(description = "ISBN of the book (e.g. 0000913154)") @PathVariable
                    String isbn) {
        return bookService.getById(isbn);
    }

    @Operation(
            summary = "Create a new book",
            description = "Requires ADMIN rights. Adds a new book to the database.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "Book created successfully"),
                @ApiResponse(
                        responseCode = "400",
                        description = "Invalid input data (validation error)"),
                @ApiResponse(responseCode = "401", description = "Unauthorized (Token missing)")
            })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDto create(@Valid @RequestBody BookCreateDto dto) {
        return bookService.create(dto);
    }

    @Operation(summary = "Update book details", description = "Update book details by ISBN")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Book updated successfully"),
                @ApiResponse(responseCode = "404", description = "Book not found"),
                @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    @PutMapping("/{isbn}")
    public BookDto update(@PathVariable String isbn, @Valid @RequestBody BookUpdateDto dto) {
        return bookService.update(isbn, dto);
    }

    @Operation(summary = "Delete a book", description = "Removes a book permanently")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
                @ApiResponse(responseCode = "404", description = "Book not found")
            })
    @DeleteMapping("/{isbn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String isbn) {
        bookService.delete(isbn);
    }
}
