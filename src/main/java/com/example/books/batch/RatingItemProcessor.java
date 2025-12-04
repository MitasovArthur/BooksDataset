package com.example.books.batch;

import com.example.books.batch.dto.RatingCsvDto;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.BookRepository;
import com.example.books.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RatingItemProcessor implements ItemProcessor<RatingCsvDto, RatingEntity> {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    @Override
    public RatingEntity process(RatingCsvDto item) throws Exception {
        Long userId;
        Integer score;
        String isbn = item.getIsbn().replace("\"", "");

        try {
            userId = Long.parseLong(item.getUserId().replace("\"", ""));
            score = Integer.parseInt(item.getRating().replace("\"", ""));
        } catch (NumberFormatException e) {
            return null;
        }

        if (!userRepository.existsById(userId)) {
            return null;
        }

        if (!bookRepository.existsById(isbn)) {
            return null;
        }

        RatingEntity ratingEntity = new RatingEntity();
        ratingEntity.setScore(score);

        UserEntity userRef = new UserEntity();
        userRef.setUserId(userId);
        ratingEntity.setUser(userRef);

        BookEntity bookRef = new BookEntity();
        bookRef.setIsbn(isbn);
        ratingEntity.setBook(bookRef);

        return ratingEntity;
    }
}
