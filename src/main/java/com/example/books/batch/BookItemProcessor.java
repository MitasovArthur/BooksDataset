package com.example.books.batch;

import com.example.books.batch.dto.BookCsvDto;
import com.example.books.model.entity.AuthorEntity;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.PublisherEntity;
import com.example.books.repository.AuthorRepository;
import com.example.books.repository.PublisherRepository;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookItemProcessor implements ItemProcessor<BookCsvDto, BookEntity> {

    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    private final Map<String, Long> authorIdCache = new HashMap<>();
    private final Map<String, Long> publisherIdCache = new HashMap<>();

    @Override
    public BookEntity process(BookCsvDto item) throws Exception {
        BookEntity book = new BookEntity();

        book.setIsbn(clean(item.getIsbn()));

        String title = clean(item.getTitle());
        if (title.length() > 200) title = title.substring(0, 200);
        book.setBookTitle(title);

        try {
            book.setYearOfPublication(Integer.parseInt(clean(item.getYear())));
        } catch (NumberFormatException e) {
            book.setYearOfPublication(0);
        }

        book.setImageUrlS(clean(item.getUrlS()));
        book.setImageUrlM(clean(item.getUrlM()));
        book.setImageUrlL(clean(item.getUrlL()));

        String pubName = clean(item.getPublisher());
        if (pubName.length() > 255) pubName = pubName.substring(0, 255);
        if (pubName.isEmpty()) pubName = "Unknown";

        PublisherEntity publisher = getRealPublisher(pubName);
        book.setPublisher(publisher);

        String authName = clean(item.getAuthor());
        if (authName.length() > 255) authName = authName.substring(0, 255);
        if (authName.isEmpty()) authName = "Unknown";

        AuthorEntity author = getRealAuthor(authName);
        book.getAuthors().add(author);

        return book;
    }

    private PublisherEntity getRealPublisher(String name) {
        if (publisherIdCache.containsKey(name)) {
            Long id = publisherIdCache.get(name);
            return publisherRepository.findById(id).orElseGet(() -> createAndSavePublisher(name));
        }

        return publisherRepository
                .findByPublisherName(name)
                .map(
                        existing -> {
                            publisherIdCache.put(name, existing.getPublisherId());
                            return existing;
                        })
                .orElseGet(() -> createAndSavePublisher(name));
    }

    private PublisherEntity createAndSavePublisher(String name) {
        PublisherEntity p = new PublisherEntity();
        p.setPublisherName(name);
        PublisherEntity saved = publisherRepository.save(p);
        publisherIdCache.put(name, saved.getPublisherId());
        return saved;
    }

    private AuthorEntity getRealAuthor(String name) {
        if (authorIdCache.containsKey(name)) {
            Long id = authorIdCache.get(name);
            return authorRepository.findById(id).orElseGet(() -> createAndSaveAuthor(name));
        }

        return authorRepository
                .findByAuthorName(name)
                .map(
                        existing -> {
                            authorIdCache.put(name, existing.getAuthorId());
                            return existing;
                        })
                .orElseGet(() -> createAndSaveAuthor(name));
    }

    private AuthorEntity createAndSaveAuthor(String name) {
        AuthorEntity a = new AuthorEntity();
        a.setAuthorName(name);
        AuthorEntity saved = authorRepository.save(a);
        authorIdCache.put(name, saved.getAuthorId());
        return saved;
    }

    private String clean(String input) {
        if (input == null) return "";
        return input.replace("\"", "").trim();
    }
}
