package com.example.books.service.impl;

import com.example.books.model.dto.publisherDto.PublisherCreateDto;
import com.example.books.model.dto.publisherDto.PublisherDto;
import com.example.books.model.dto.publisherDto.PublisherUpdateDto;
import com.example.books.model.entity.PublisherEntity;
import com.example.books.repository.PublisherRepository;
import com.example.books.service.PublisherService;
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
public class PublisherServiceImpl implements PublisherService {

    private final PublisherRepository publisherRepository;
    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(PublisherServiceImpl.class);

    @Override
    public Page<PublisherDto> getAll(Pageable pageable) {
        log.debug("Request to get all Publishers with pagination");
        Page<PublisherEntity> publishersPage = publisherRepository.findAll(pageable);
        return publishersPage.map(entity -> modelMapper.map(entity, PublisherDto.class));
    }

    @Override
    @Transactional(readOnly = true)
    public PublisherDto getById(Long id) {
        log.debug("Request to get Publisher by id: {}", id);

        PublisherEntity entity =
                publisherRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Publisher not found with id: " + id));

        return modelMapper.map(entity, PublisherDto.class);
    }

    @Override
    @Transactional
    public PublisherDto create(PublisherCreateDto createDto) {
        log.info("Request to create new Publisher: {}", createDto.getPublisherName());

        PublisherEntity entity = modelMapper.map(createDto, PublisherEntity.class);
        PublisherEntity saveEntity = publisherRepository.save(entity);

        return modelMapper.map(saveEntity, PublisherDto.class);
    }

    @Override
    @Transactional
    public PublisherDto update(Long id, PublisherUpdateDto updateDto) {
        log.info("Request to update Publisher with id: {}", id);

        PublisherEntity existingEntity =
                publisherRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Publisher not found with id: " + id));

        modelMapper.map(updateDto, existingEntity);

        PublisherEntity updateEntity = publisherRepository.save(existingEntity);
        return modelMapper.map(updateEntity, PublisherDto.class);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Request to delete Publisher with id: {}", id);

        if (!publisherRepository.existsById(id)) {
            throw new EntityNotFoundException("Cannot delete. Publisher not found with id: " + id);
        }

        publisherRepository.deleteById(id);
    }
}
