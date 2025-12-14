package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.LocationDto;
import com.example.books.model.dto.UserDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.UserRepository;
import com.example.books.service.LocationService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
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
        UserDto inputDto = new UserDto();
        inputDto.setUserId(userId);
        inputDto.setUserAge(25L);

        LocationDto locDto = new LocationDto();
        locDto.setValue("nyc");
        inputDto.setLocationTags(Set.of(locDto));

        LocationEntity locEntity = new LocationEntity(10L, "nyc");
        UserEntity savedEntity = new UserEntity();
        savedEntity.setUserId(userId);

        when(userRepository.existsById(userId)).thenReturn(false);
        when(locationService.findOrCreateEntity("nyc")).thenReturn(locEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, UserDto.class)).thenReturn(inputDto);

        UserDto result = userService.create(inputDto);

        assertNotNull(result);
        verify(locationService).findOrCreateEntity("nyc");
        verify(userRepository).save(argThat(user -> user.getLocationTags().contains(locEntity)));
    }

    @Test
    void create_ShouldThrow_WhenUserExists() {
        UserDto dto = new UserDto();
        dto.setUserId(1L);
        when(userRepository.existsById(1L)).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> userService.create(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void update_ShouldUpdateAgeAndTags_WhenFound() {
        Long id = 1L;
        UserDto updateDto = new UserDto();
        updateDto.setUserAge(30L);
        LocationDto locDto = new LocationDto();
        locDto.setValue("london");
        updateDto.setLocationTags(Set.of(locDto));

        UserEntity existingUser = new UserEntity();
        existingUser.setUserId(id);
        existingUser.setUserAge(20L);

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(locationService.findOrCreateEntity("london"))
                .thenReturn(new LocationEntity(2L, "london"));
        when(userRepository.save(existingUser)).thenReturn(existingUser);
        when(modelMapper.map(existingUser, UserDto.class)).thenReturn(updateDto);

        userService.update(id, updateDto);

        assertEquals(30L, existingUser.getUserAge());
        assertEquals(1, existingUser.getLocationTags().size());
        verify(userRepository).save(existingUser);
    }

    @Test
    void delete_ShouldThrow_WhenNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> userService.delete(99L));
    }
}
