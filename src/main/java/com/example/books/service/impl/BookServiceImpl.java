package com.example.books.service.impl;

import com.example.books.model.dto.BookDto;
import com.example.books.model.dto.shortDto.AuthorShortDto;
import com.example.books.model.entity.AuthorEntity;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.PublisherEntity;
import com.example.books.repository.AuthorRepository;
import com.example.books.repository.BookRepository;
import com.example.books.repository.PublisherRepository;
import com.example.books.service.BookService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    @Override
    @Transactional(readOnly = true)
    public List<BookDto> getAll() {
        log.debug("Request to get all Books");

        return bookRepository.findAll().stream()
                .map(entity -> modelMapper.map(entity, BookDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookDto getById(String isbn) {
        log.debug("Request to get Book by ISBN: {}", isbn);
        BookEntity entity =
                bookRepository
                        .findById(isbn)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Book not found with ISBN: " + isbn));
        return modelMapper.map(entity, BookDto.class);
    }

    @Override
    @Transactional
    public BookDto create(BookDto dto) {
        log.info("Request to create Book with ISBN: {}", dto.getIsbn());

        if (bookRepository.existsById(dto.getIsbn())) {
            throw new EntityExistsException("Book with this ISBN already exists: " + dto.getIsbn());
        }
        BookEntity bookEntity = modelMapper.map(dto, BookEntity.class);

        if (dto.getPublisher() != null && dto.getPublisher().getPublisherId() != null) {
            PublisherEntity publisher =
                    publisherRepository
                            .findById(dto.getPublisher().getPublisherId())
                            .orElseThrow(
                                    () ->
                                            new EntityNotFoundException(
                                                    "Publisher not found with id: "
                                                            + dto.getPublisher().getPublisherId()));
            bookEntity.setPublisher(publisher);
        } else {
            throw new IllegalArgumentException("Book must have a Publisher!");
        }

        if (dto.getAuthors() != null && !dto.getAuthors().isEmpty()) {
            List<Long> authorIds =
                    dto.getAuthors().stream()
                            .map(AuthorShortDto::getAuthorId)
                            .collect(Collectors.toList());
            List<AuthorEntity> authors = authorRepository.findAllById(authorIds);
            if (authors.size() != authorIds.size()) {
                throw new EntityNotFoundException(
                        "Some authors from the list were not found in DB");
            }
            bookEntity.setAuthors(authors);
        }

        BookEntity savedBook = bookRepository.save(bookEntity);
        return modelMapper.map(savedBook, BookDto.class);
    }

    @Override
    @Transactional
    public BookDto update(String isbn, BookDto dto) {
        log.info("Request to update Book with ISBN: {}", isbn);

        // 1. Ищем старую книгу
        BookEntity existingBook =
                bookRepository
                        .findById(isbn)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Book not found with ISBN: " + isbn));

        // 2. Обновляем простые поля
        existingBook.setBookTitle(dto.getBookTitle());
        existingBook.setYearOfPublication(dto.getYearOfPublication());
        existingBook.setImageUrlS(dto.getImageUrlS());
        existingBook.setImageUrlM(dto.getImageUrlM());
        existingBook.setImageUrlL(dto.getImageUrlL());

        // 3. Обновляем ИЗДАТЕЛЯ (если он изменился)
        if (dto.getPublisher() != null && dto.getPublisher().getPublisherId() != null) {
            PublisherEntity newPublisher =
                    publisherRepository
                            .findById(dto.getPublisher().getPublisherId())
                            .orElseThrow(() -> new EntityNotFoundException("Publisher not found"));
            existingBook.setPublisher(newPublisher);
        }

        // 4. Обновляем АВТОРОВ (полная перезапись списка)
        if (dto.getAuthors() != null) {
            List<Long> newAuthorIds =
                    dto.getAuthors().stream()
                            .map(AuthorShortDto::getAuthorId)
                            .collect(Collectors.toList());
            List<AuthorEntity> newAuthors = authorRepository.findAllById(newAuthorIds);
            existingBook.setAuthors(newAuthors);
        }

        BookEntity updatedBook = bookRepository.save(existingBook);
        return modelMapper.map(updatedBook, BookDto.class);
    }

    @Override
    @Transactional
    public void delete(String isbn) {
        log.info("Request to delete Book with ISBN: {}", isbn);

        if (!bookRepository.existsById(isbn)) {
            throw new EntityNotFoundException("Book not found with ISBN: " + isbn);
        }
        bookRepository.deleteById(isbn);
    }
}
