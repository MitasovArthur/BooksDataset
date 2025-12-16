package com.example.books.service.impl;

import com.example.books.model.dto.authorDto.AuthorCreateDto;
import com.example.books.model.dto.authorDto.AuthorDto;
import com.example.books.model.dto.authorDto.AuthorUpdateDto;
import com.example.books.model.entity.AuthorEntity;
import com.example.books.repository.AuthorRepository;
import com.example.books.service.AuthorService;
import jakarta.persistence.EntityNotFoundException;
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
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;
    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(AuthorServiceImpl.class);

    @Override
    public Page<AuthorDto> getAll(Pageable pageable) {
        log.debug("Request to get all Authors with pagination");
        Page<AuthorEntity> authorPage = authorRepository.findAll(pageable);
        return authorPage.map(entity -> modelMapper.map(entity, AuthorDto.class));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorDto getById(Long id) {
        log.debug("Request to get Author by id: {}", id);

        AuthorEntity entity =
                authorRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Author not found with id: " + id));

        return modelMapper.map(entity, AuthorDto.class);
    }

    @Override
    @Transactional
    public AuthorDto create(AuthorCreateDto createDto) {
        log.info("Request to create new Author: {}", createDto.getAuthorName());

        AuthorEntity entity = modelMapper.map(createDto, AuthorEntity.class);
        AuthorEntity savedEntity = authorRepository.save(entity);
        log.info("Author created with id: {}", savedEntity.getAuthorId());

        return modelMapper.map(savedEntity, AuthorDto.class);
    }

    @Override
    @Transactional
    public AuthorDto update(Long id, AuthorUpdateDto updateDto) {
        log.info("Request to update Author with id: {}", id);

        AuthorEntity existingEntity =
                authorRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Author not found with id: " + id));

        modelMapper.map(updateDto, existingEntity);

        AuthorEntity updatedEntity = authorRepository.save(existingEntity);
        return modelMapper.map(updatedEntity, AuthorDto.class);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Request to delete Author with id: {}", id);

        if (!authorRepository.existsById(id)) {
            throw new EntityNotFoundException("Cannot delete. Author not found with id: " + id);
        }

        authorRepository.deleteById(id);
    }
}
