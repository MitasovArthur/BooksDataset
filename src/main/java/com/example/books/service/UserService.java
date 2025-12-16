package com.example.books.service;

import com.example.books.model.dto.userDto.UserCreateDto;
import com.example.books.model.dto.userDto.UserDto;
import com.example.books.model.dto.userDto.UserUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<UserDto> getAll(Pageable pageable);

    UserDto getById(Long id);

    UserDto create(UserCreateDto createDto);

    UserDto update(Long id, UserUpdateDto updateDto);

    void delete(Long id);
}
