package com.example.books.service.impl;

import com.example.books.model.dto.ratingDto.RatingCreateDto;
import com.example.books.model.dto.ratingDto.RatingDto;
import com.example.books.model.dto.ratingDto.RatingUpdateDto;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.BookRepository;
import com.example.books.repository.RatingRepository;
import com.example.books.repository.UserRepository;
import com.example.books.service.RatingService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;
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
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(RatingServiceImpl.class);

    @Override
    public Page<RatingDto> getAll(Pageable pageable) {
        log.debug("Request to get all Ratings with pagination");
        Page<RatingEntity> ratingsPage = ratingRepository.findAll(pageable);
        return ratingsPage.map(entity -> modelMapper.map(entity, RatingDto.class));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingDto> getRatingsByBook(String isbn) {
        List<RatingEntity> ratings = ratingRepository.findAllByBook_Isbn(isbn);

        return ratings.stream()
                .map(entity -> modelMapper.map(entity, RatingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingDto> getRatingsByUser(Long userId) {
        List<RatingEntity> ratings = ratingRepository.findAllByUser_UserId(userId);

        return ratings.stream()
                .map(entity -> modelMapper.map(entity, RatingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RatingDto create(RatingCreateDto createDto) {
        if (ratingRepository.existsByUser_UserIdAndBook_Isbn(
                createDto.getUserId(), createDto.getBookIsbn())) {
            throw new EntityExistsException(
                    "User "
                            + createDto.getUserId()
                            + " already rated book "
                            + createDto.getBookIsbn());
        }

        RatingEntity ratingEntity = new RatingEntity();
        ratingEntity.setScore(createDto.getScore());

        UserEntity user =
                userRepository
                        .findById(createDto.getUserId())
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "User not found: " + createDto.getUserId()));

        BookEntity book =
                bookRepository
                        .findById(createDto.getBookIsbn())
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Book not found: " + createDto.getBookIsbn()));

        ratingEntity.setUser(user);
        ratingEntity.setBook(book);

        RatingEntity savedRating = ratingRepository.save(ratingEntity);
        return modelMapper.map(savedRating, RatingDto.class);
    }

    @Override
    @Transactional
    public RatingDto update(Long id, RatingUpdateDto updateDto) {
        RatingEntity existingRating =
                ratingRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Rating not found: " + id));

        existingRating.setScore(updateDto.getScore());

        RatingEntity updatedRating = ratingRepository.save(existingRating);
        return modelMapper.map(updatedRating, RatingDto.class);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!ratingRepository.existsById(id)) {
            throw new EntityNotFoundException("Rating not found: " + id);
        }
        ratingRepository.deleteById(id);
    }
}
