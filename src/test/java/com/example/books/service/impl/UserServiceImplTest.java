package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.userDto.UserCreateDto;
import com.example.books.model.dto.userDto.UserDto;
import com.example.books.model.dto.userDto.UserUpdateDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.UserRepository;
import com.example.books.service.LocationService;
import jakarta.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private LocationService locationService;
    @Mock private ModelMapper modelMapper;

    @InjectMocks private UserServiceImpl userService;

    @Test
    void getAll_ShouldReturnPage() {
        Pageable p = PageRequest.of(0, 10);
        UserEntity entity = new UserEntity();
        Page<UserEntity> page = new PageImpl<>(List.of(entity));

        when(userRepository.findAll(p)).thenReturn(page);
        when(modelMapper.map(entity, UserDto.class)).thenReturn(new UserDto());

        Page<UserDto> result = userService.getAll(p);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getById_ShouldReturnDto_WhenFound() {
        Long id = 1L;
        UserEntity entity = new UserEntity();
        entity.setUserId(id);
        UserDto dto = new UserDto();
        dto.setUserId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(entity));
        when(modelMapper.map(entity, UserDto.class)).thenReturn(dto);

        UserDto result = userService.getById(id);
        assertEquals(id, result.getUserId());
    }

    @Test
    void create_ShouldSaveWithTags_WhenValid() {
        Long userId = 1L;
        Set<String> locationNames = Set.of("nyc", "la");

        UserCreateDto createDto = new UserCreateDto();
        createDto.setUserId(userId);
        createDto.setLocations(locationNames);

        UserEntity mappedEntity = new UserEntity();
        mappedEntity.setUserId(userId);
        mappedEntity.setLocationTags(new HashSet<>());

        Set<LocationEntity> locEntities =
                Set.of(new LocationEntity(10L, "nyc"), new LocationEntity(11L, "la"));

        UserEntity savedEntity = new UserEntity();
        savedEntity.setUserId(userId);
        savedEntity.setLocationTags(locEntities);

        UserDto resultDto = new UserDto();
        resultDto.setUserId(userId);

        when(userRepository.existsById(userId)).thenReturn(false);
        when(modelMapper.map(createDto, UserEntity.class)).thenReturn(mappedEntity);

        when(locationService.findOrCreateAll(locationNames)).thenReturn(locEntities);

        when(userRepository.save(any(UserEntity.class))).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, UserDto.class)).thenReturn(resultDto);

        userService.create(createDto);

        verify(locationService).findOrCreateAll(locationNames);
        verify(userRepository).save(argThat(user -> user.getLocationTags().size() == 2));
    }

    @Test
    void update_ShouldUpdateAgeAndTags_WhenFound() {
        Long id = 1L;
        Set<String> newLocNames = Set.of("london");

        UserUpdateDto updateDto = new UserUpdateDto();
        updateDto.setUserAge(30L);
        updateDto.setLocations(newLocNames);

        UserEntity existingUser = new UserEntity();
        existingUser.setUserId(id);
        existingUser.setUserAge(20L);
        existingUser.setLocationTags(new HashSet<>());

        Set<LocationEntity> newLocEntities = Set.of(new LocationEntity(2L, "london"));

        UserDto resultDto = new UserDto();
        resultDto.setUserId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(locationService.findOrCreateAll(newLocNames)).thenReturn(newLocEntities);

        doAnswer(
                        invocation -> {
                            UserUpdateDto source = invocation.getArgument(0);
                            UserEntity target = invocation.getArgument(1);
                            target.setUserAge(source.getUserAge());
                            return null;
                        })
                .when(modelMapper)
                .map(any(UserUpdateDto.class), any(UserEntity.class));

        when(userRepository.save(existingUser)).thenReturn(existingUser);
        when(modelMapper.map(existingUser, UserDto.class)).thenReturn(resultDto);

        userService.update(id, updateDto);

        verify(modelMapper).map(updateDto, existingUser);
        verify(locationService).findOrCreateAll(newLocNames);

        verify(userRepository)
                .save(
                        argThat(
                                user ->
                                        user.getLocationTags().size() == 1
                                                && user.getUserAge() == 30L));
    }

    @Test
    void delete_ShouldThrow_WhenNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> userService.delete(99L));
    }
}
