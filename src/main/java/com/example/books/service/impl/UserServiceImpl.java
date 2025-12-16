package com.example.books.service.impl;

import com.example.books.model.dto.userDto.UserCreateDto;
import com.example.books.model.dto.userDto.UserDto;
import com.example.books.model.dto.userDto.UserUpdateDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.UserRepository;
import com.example.books.service.LocationService;
import com.example.books.service.UserService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final LocationService locationService;
    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public Page<UserDto> getAll(Pageable pageable) {
        log.debug("Request to get all Users with pagination");
        return userRepository
                .findAll(pageable)
                .map(entity -> modelMapper.map(entity, UserDto.class));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getById(Long id) {
        UserEntity entity =
                userRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new EntityNotFoundException("User not found with id: " + id));
        return modelMapper.map(entity, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto create(UserCreateDto createDto) {
        log.info("Request to create User with id: {}", createDto.getUserId());

        if (userRepository.existsById(createDto.getUserId())) {
            throw new EntityExistsException(
                    "User with this ID already exists: " + createDto.getUserId());
        }

        UserEntity entity = modelMapper.map(createDto, UserEntity.class);

        if (createDto.getLocations() != null && !createDto.getLocations().isEmpty()) {
            Set<LocationEntity> locations =
                    locationService.findOrCreateAll(createDto.getLocations());
            entity.setLocationTags(locations);
        }

        UserEntity savedUser = userRepository.save(entity);
        return modelMapper.map(savedUser, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto update(Long id, UserUpdateDto updateDto) {
        log.info("Request to update User with id: {}", id);

        UserEntity existingUser =
                userRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new EntityNotFoundException("User not found with id: " + id));

        modelMapper.map(updateDto, existingUser);

        if (updateDto.getLocations() != null) {
            Set<LocationEntity> newLocations =
                    locationService.findOrCreateAll(updateDto.getLocations());
            existingUser.setLocationTags(newLocations);
        }

        UserEntity savedUser = userRepository.save(existingUser);
        return modelMapper.map(savedUser, UserDto.class);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
