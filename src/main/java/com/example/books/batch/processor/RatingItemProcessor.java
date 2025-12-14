package com.example.books.batch.processor;

import com.example.books.batch.dto.RatingCsvDto;
import com.example.books.batch.service.CacheService;
import com.example.books.batch.util.BatchStringUtil;
import com.example.books.model.entity.RatingEntity;
import com.example.books.repository.BookRepository;
import com.example.books.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RatingItemProcessor implements ItemProcessor<RatingCsvDto, RatingEntity> {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final CacheService cacheService;

    @Override
    public RatingEntity process(RatingCsvDto item) {
        String isbn = BatchStringUtil.clean(item.getIsbn());

        if (!cacheService.isbnExists(isbn)) return null;

        Long userId;
        Integer score;
        try {
            userId = Long.parseLong(BatchStringUtil.clean(item.getUserId()));

            if (!cacheService.userIdExists(userId)) {
                return null;
            }
            score = Integer.parseInt(BatchStringUtil.clean(item.getRating()));
        } catch (Exception e) {
            return null;
        }

        RatingEntity rating = new RatingEntity();
        rating.setScore(score);
        rating.setUser(userRepository.getReferenceById(userId));
        rating.setBook(bookRepository.getReferenceById(isbn));
        return rating;
    }
}
