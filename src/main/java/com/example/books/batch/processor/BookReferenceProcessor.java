package com.example.books.batch.processor;

import com.example.books.batch.dto.BookCsvDto;
import com.example.books.batch.service.CacheService;
import com.example.books.batch.util.BatchStringUtil;
import com.example.books.model.entity.*;
import com.example.books.repository.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookReferenceProcessor implements ItemProcessor<BookCsvDto, BookEntity> {

    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;
    private final CacheService cacheService;

    private final Set<String> seenIsbns = ConcurrentHashMap.newKeySet();

    @Override
    public BookEntity process(BookCsvDto item) {
        String isbn = BatchStringUtil.clean(item.getIsbn());
        if (!seenIsbns.add(isbn)) return null;

        BookEntity book = new BookEntity();
        book.setIsbn(isbn);
        book.setBookTitle(BatchStringUtil.clean(item.getTitle()));

        try {
            String yearStr = BatchStringUtil.clean(item.getYear());
            book.setYearOfPublication(yearStr.isEmpty() ? 0 : Integer.parseInt(yearStr));
        } catch (Exception e) {
            book.setYearOfPublication(0);
        }

        book.setImageUrlS(BatchStringUtil.clean(item.getUrlS()));
        book.setImageUrlM(BatchStringUtil.clean(item.getUrlM()));
        book.setImageUrlL(BatchStringUtil.clean(item.getUrlL()));

        String pubName = BatchStringUtil.clean(item.getPublisher());
        if (pubName.isEmpty()) pubName = "Unknown";

        Long pubId = cacheService.getPublisherId(pubName);
        if (pubId == null) pubId = cacheService.getPublisherId("Unknown");

        if (pubId != null) {
            book.setPublisher(publisherRepository.getReferenceById(pubId));
        } else {
            return null;
        }

        String authName = BatchStringUtil.clean(item.getAuthor());
        if (!authName.isEmpty()) {
            Long authId = cacheService.getAuthorId(authName);
            if (authId != null) {
                book.getAuthors().add(authorRepository.getReferenceById(authId));
            }
        }
        return book;
    }
}
