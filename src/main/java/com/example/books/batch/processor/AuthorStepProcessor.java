package com.example.books.batch.processor;

import com.example.books.batch.dto.BookCsvDto;
import com.example.books.batch.util.BatchStringUtil;
import com.example.books.model.entity.AuthorEntity;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthorStepProcessor implements ItemProcessor<BookCsvDto, AuthorEntity> {

    private final Set<String> seenAuthors = ConcurrentHashMap.newKeySet();

    @Override
    public AuthorEntity process(BookCsvDto item) {
        String name = BatchStringUtil.clean(item.getAuthor());

        if (name.isEmpty()) return null;
        if (name.length() > 255) name = name.substring(0, 255);

        if (!seenAuthors.add(name)) {
            return null;
        }

        AuthorEntity author = new AuthorEntity();
        author.setAuthorName(name);
        return author;
    }
}
