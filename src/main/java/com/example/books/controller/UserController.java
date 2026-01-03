package com.example.books.controller;

import com.example.books.model.dto.userDto.UserCreateDto;
import com.example.books.model.dto.userDto.UserDto;
import com.example.books.model.dto.userDto.UserUpdateDto;
import com.example.books.service.UserService;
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
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Operations related to users management")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Get all users",
            description = "Returns a list of registered users with pagination")
    @GetMapping
    public Page<UserDto> getAll(@ParameterObject @PageableDefault(size = 20, sort = "userAge") Pageable pageable) {
        return userService.getAll(pageable);
    }

    @Operation(summary = "Find user by ID", description = "Returns a single user details")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "User found",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = UserDto.class))),
                @ApiResponse(responseCode = "404", description = "User not found")
            })
    @GetMapping("/{id}")
    public UserDto getById(
            @Parameter(description = "ID of the user", example = "1") @PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(summary = "Register a new user", description = "Creates a new user account")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "User created successfully"),
                @ApiResponse(
                        responseCode = "400",
                        description = "Invalid input data (e.g. email already exists)")
            })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@Valid @RequestBody UserCreateDto dto) {
        return userService.create(dto);
    }

    @Operation(summary = "Update user profile", description = "Update user details by ID")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "User updated successfully"),
                @ApiResponse(responseCode = "404", description = "User not found"),
                @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    @PutMapping("/{id}")
    public UserDto update(
            @Parameter(description = "ID of the user to update", example = "1") @PathVariable
                    Long id,
            @Valid @RequestBody UserUpdateDto dto) {
        return userService.update(id, dto);
    }

    @Operation(summary = "Delete user", description = "Removes a user account permanently")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "User deleted successfully"),
                @ApiResponse(responseCode = "404", description = "User not found")
            })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "ID of the user to delete", example = "1") @PathVariable
                    Long id) {
        userService.delete(id);
    }
}
