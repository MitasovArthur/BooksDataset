package com.example.books.batch.processor;

import com.example.books.batch.dto.BookCsvDto;
import com.example.books.batch.util.BatchStringUtil;
import com.example.books.model.entity.PublisherEntity;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PublisherStepProcessor implements ItemProcessor<BookCsvDto, PublisherEntity> {

    private final Set<String> seenPublishers = ConcurrentHashMap.newKeySet();

    @Override
    public PublisherEntity process(BookCsvDto item) {
        String name = BatchStringUtil.clean(item.getPublisher());

        if (name.isEmpty()) name = "Unknown";
        if (name.length() > 255) name = name.substring(0, 255);

        if (!seenPublishers.add(name)) {
            return null;
        }

        PublisherEntity publisher = new PublisherEntity();
        publisher.setPublisherName(name);
        return publisher;
    }
}
