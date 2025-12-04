package com.example.books.service.impl;

import com.example.books.model.dto.LocationDto;
import com.example.books.model.dto.UserDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.UserRepository;
import com.example.books.service.LocationService;
import com.example.books.service.UserService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import java.util.HashSet;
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
        Page<UserEntity> UsersPage = userRepository.findAll(pageable);
        return UsersPage.map(entity -> modelMapper.map(entity, UserDto.class));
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
    public UserDto create(UserDto dto) {
        log.info("Request to create User with id: {}", dto.getUserId());

        if (userRepository.existsById(dto.getUserId())) {
            throw new EntityExistsException("User with this ID already exists: " + dto.getUserId());
        }

        UserEntity entity = new UserEntity();
        entity.setUserId(dto.getUserId());
        entity.setUserAge(dto.getUserAge());

        if (dto.getLocationTags() != null) {
            Set<LocationEntity> tags = processTags(dto.getLocationTags());
            entity.setLocationTags(tags);
        }

        return modelMapper.map(userRepository.save(entity), UserDto.class);
    }

    @Override
    @Transactional
    public UserDto update(Long id, UserDto dto) {
        log.info("Request to update User with id: {}", id);

        UserEntity existingUser =
                userRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new EntityNotFoundException("User not found with id: " + id));

        existingUser.setUserAge(dto.getUserAge());

        if (dto.getLocationTags() != null) {
            Set<LocationEntity> tags = processTags(dto.getLocationTags());
            existingUser.setLocationTags(tags);
        }

        return modelMapper.map(userRepository.save(existingUser), UserDto.class);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private Set<LocationEntity> processTags(Set<LocationDto> dtos) {
        Set<LocationEntity> entities = new HashSet<>();
        for (LocationDto tagDto : dtos) {
            entities.add(locationService.findOrCreateEntity(tagDto.getValue()));
        }
        return entities;
    }
}
