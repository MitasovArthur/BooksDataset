package com.example.books.service.impl;

import com.example.books.model.dto.bookDto.BookCreateDto;
import com.example.books.model.dto.bookDto.BookDto;
import com.example.books.model.dto.bookDto.BookUpdateDto;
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
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    @Override
    @Transactional(readOnly = true)
    public Page<BookDto> getAll(Pageable pageable) {
        log.debug("Request to get all Books with pagination");
        Page<BookEntity> booksPage = bookRepository.findAll(pageable);
        return booksPage.map(entity -> modelMapper.map(entity, BookDto.class));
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
    public BookDto create(BookCreateDto createDto) {
        log.info("Request to create Book with ISBN: {}", createDto.getIsbn());

        if (bookRepository.existsById(createDto.getIsbn())) {
            throw new EntityExistsException("Book already exists: " + createDto.getIsbn());
        }
        BookEntity bookEntity = modelMapper.map(createDto, BookEntity.class);

        PublisherEntity publisher =
                publisherRepository
                        .findById(createDto.getPublisherId())
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Publisher not found with id: "
                                                        + createDto.getPublisherId()));
        bookEntity.setPublisher(publisher);

        if (createDto.getAuthorIds() != null && !createDto.getAuthorIds().isEmpty()) {
            List<AuthorEntity> authors = authorRepository.findAllById(createDto.getAuthorIds());
            if (authors.size() != createDto.getAuthorIds().size()) {
                throw new EntityNotFoundException("Some authors not found in DB");
            }
            bookEntity.setAuthors(authors);
        }

        BookEntity savedBook = bookRepository.save(bookEntity);
        return modelMapper.map(savedBook, BookDto.class);
    }

    @Override
    @Transactional
    public BookDto update(String isbn, BookUpdateDto updateDto) {
        log.info("Request to update Book with ISBN: {}", isbn);

        BookEntity existingBook =
                bookRepository
                        .findById(isbn)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Book not found with ISBN: " + isbn));

        modelMapper.map(updateDto, existingBook);

        if (updateDto.getPublisherId() != null) {
            PublisherEntity newPublisher =
                    publisherRepository
                            .findById(updateDto.getPublisherId())
                            .orElseThrow(
                                    () ->
                                            new EntityNotFoundException(
                                                    "Publisher not found with id: "
                                                            + updateDto.getPublisherId()));
            existingBook.setPublisher(newPublisher);
        }

        if (updateDto.getAuthorIds() != null) {
            List<AuthorEntity> newAuthors = authorRepository.findAllById(updateDto.getAuthorIds());

            if (newAuthors.size() != updateDto.getAuthorIds().size()) {
                throw new EntityNotFoundException("Some authors not found");
            }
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
