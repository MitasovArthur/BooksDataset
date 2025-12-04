package com.example.books.service.impl;

import com.example.books.model.dto.RatingDto;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.BookRepository;
import com.example.books.repository.RatingRepository;
import com.example.books.repository.UserRepository;
import com.example.books.service.RatingService;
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
        return ratingRepository.findAll().stream()
                .filter(r -> r.getBook().getIsbn().equals(isbn))
                .map(entity -> modelMapper.map(entity, RatingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingDto> getRatingsByUser(Long userId) {
        return ratingRepository.findAll().stream()
                .filter(r -> r.getUser().getUserId().equals(userId))
                .map(entity -> modelMapper.map(entity, RatingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RatingDto create(RatingDto dto) {
        String isbn = dto.getBook().getIsbn();
        Long userId = dto.getUser().getUserId();

        log.info("Request to add rating for book {} by user {}", isbn, userId);

        BookEntity book =
                bookRepository
                        .findById(isbn)
                        .orElseThrow(() -> new EntityNotFoundException("Book not found: " + isbn));

        UserEntity user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new EntityNotFoundException("User not found: " + userId));

        RatingEntity rating = new RatingEntity();
        rating.setScore(dto.getScore());
        rating.setBook(book);
        rating.setUser(user);

        RatingEntity savedRating = ratingRepository.save(rating);
        return modelMapper.map(savedRating, RatingDto.class);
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
