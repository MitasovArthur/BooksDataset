package com.example.books.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import com.example.books.model.dto.bookDto.BookCreateDto;
import com.example.books.model.dto.bookDto.BookDto;
import com.example.books.model.dto.bookDto.BookUpdateDto;
import com.example.books.model.entity.AuthorEntity;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.PublisherEntity;
import com.example.books.repository.AuthorRepository;
import com.example.books.repository.BookRepository;
import com.example.books.repository.PublisherRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock private BookRepository bookRepository;
    @Mock private AuthorRepository authorRepository;
    @Mock private PublisherRepository publisherRepository;
    @Mock private ModelMapper modelMapper;

    @InjectMocks private BookServiceImpl bookService;

    @Test
    void getAll_ShouldReturnPageOfDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        BookEntity entity = new BookEntity();
        entity.setIsbn("123");
        Page<BookEntity> page = new PageImpl<>(List.of(entity));
        BookDto dto = new BookDto();
        dto.setIsbn("123");

        when(bookRepository.findAll(pageable)).thenReturn(page);
        when(modelMapper.map(entity, BookDto.class)).thenReturn(dto);

        Page<BookDto> result = bookService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("123", result.getContent().get(0).getIsbn());
        verify(bookRepository).findAll(pageable);
    }

    @Test
    void getById_ShouldReturnDto_WhenFound() {
        String isbn = "123";
        BookEntity entity = new BookEntity();
        entity.setIsbn(isbn);
        BookDto dto = new BookDto();
        dto.setIsbn(isbn);

        when(bookRepository.findById(isbn)).thenReturn(Optional.of(entity));
        when(modelMapper.map(entity, BookDto.class)).thenReturn(dto);

        BookDto result = bookService.getById(isbn);

        assertNotNull(result);
        assertEquals(isbn, result.getIsbn());
    }

    @Test
    void getById_ShouldThrow_WhenNotFound() {
        String isbn = "999";
        when(bookRepository.findById(isbn)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.getById(isbn));
    }

    @Test
    void create_ShouldSave_WhenValid() {
        String isbn = "123";

        BookCreateDto createDto = new BookCreateDto();
        createDto.setIsbn(isbn);
        createDto.setPublisherId(1L);
        createDto.setAuthorIds(List.of(10L));

        BookEntity mappedEntity = new BookEntity();
        mappedEntity.setIsbn(isbn);

        PublisherEntity publisherEntity = new PublisherEntity();
        publisherEntity.setPublisherId(1L);

        AuthorEntity authorEntity = new AuthorEntity();
        authorEntity.setAuthorId(10L);

        BookEntity savedEntity = new BookEntity();
        savedEntity.setIsbn(isbn);

        BookDto resultDto = new BookDto();
        resultDto.setIsbn(isbn);

        when(bookRepository.existsById(isbn)).thenReturn(false);
        when(modelMapper.map(createDto, BookEntity.class)).thenReturn(mappedEntity);
        when(publisherRepository.findById(1L)).thenReturn(Optional.of(publisherEntity));
        when(authorRepository.findAllById(List.of(10L))).thenReturn(List.of(authorEntity));
        when(bookRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(modelMapper.map(savedEntity, BookDto.class)).thenReturn(resultDto);

        BookDto result = bookService.create(createDto);

        assertNotNull(result);
        verify(bookRepository).save(mappedEntity);
        verify(publisherRepository).findById(1L);
        verify(authorRepository).findAllById(anyList());
    }

    @Test
    void create_ShouldThrow_WhenBookExists() {
        BookCreateDto dto = new BookCreateDto();
        dto.setIsbn("123");

        when(bookRepository.existsById("123")).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> bookService.create(dto));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void create_ShouldThrow_WhenPublisherNotFound() {
        BookCreateDto dto = new BookCreateDto();
        dto.setIsbn("123");
        dto.setPublisherId(99L);

        when(bookRepository.existsById("123")).thenReturn(false);
        when(modelMapper.map(dto, BookEntity.class)).thenReturn(new BookEntity());
        when(publisherRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.create(dto));
    }

    @Test
    void create_ShouldThrow_WhenAuthorsMismatch() {
        BookCreateDto dto = new BookCreateDto();
        dto.setIsbn("123");
        dto.setPublisherId(1L);
        dto.setAuthorIds(List.of(100L));

        when(bookRepository.existsById("123")).thenReturn(false);
        when(modelMapper.map(dto, BookEntity.class)).thenReturn(new BookEntity());
        when(publisherRepository.findById(1L)).thenReturn(Optional.of(new PublisherEntity()));
        when(authorRepository.findAllById(List.of(100L))).thenReturn(Collections.emptyList());

        assertThrows(EntityNotFoundException.class, () -> bookService.create(dto));
    }

    @Test
    void update_ShouldUpdateFields_WhenFound() {
        String isbn = "123";
        BookUpdateDto updateDto = new BookUpdateDto();
        updateDto.setBookTitle("New Title");

        BookEntity existingBook = new BookEntity();
        existingBook.setIsbn(isbn);
        existingBook.setBookTitle("Old Title");

        BookDto resultDto = new BookDto();
        resultDto.setBookTitle("New Title");

        when(bookRepository.findById(isbn)).thenReturn(Optional.of(existingBook));

        doAnswer(
                        invocation -> {
                            BookUpdateDto source = invocation.getArgument(0);
                            BookEntity target = invocation.getArgument(1);
                            target.setBookTitle(source.getBookTitle());
                            return null;
                        })
                .when(modelMapper)
                .map(any(BookUpdateDto.class), any(BookEntity.class));

        when(bookRepository.save(existingBook)).thenReturn(existingBook);
        when(modelMapper.map(existingBook, BookDto.class)).thenReturn(resultDto);

        BookDto result = bookService.update(isbn, updateDto);

        assertNotNull(result);
        verify(modelMapper).map(updateDto, existingBook);
        verify(bookRepository).save(existingBook);
    }

    @Test
    void update_ShouldThrow_WhenBookNotFound() {
        String isbn = "999";
        when(bookRepository.findById(isbn)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class, () -> bookService.update(isbn, new BookUpdateDto()));
    }

    @Test
    void update_ShouldUpdatePublisher_WhenProvided() {
        String isbn = "123";
        BookUpdateDto updateDto = new BookUpdateDto();
        updateDto.setPublisherId(2L);

        BookEntity existingBook = new BookEntity();
        PublisherEntity newPublisher = new PublisherEntity();
        newPublisher.setPublisherId(2L);

        when(bookRepository.findById(isbn)).thenReturn(Optional.of(existingBook));
        when(publisherRepository.findById(2L)).thenReturn(Optional.of(newPublisher));

        doAnswer(invocation -> null)
                .when(modelMapper)
                .map(any(BookUpdateDto.class), any(BookEntity.class));

        when(bookRepository.save(existingBook)).thenReturn(existingBook);
        when(modelMapper.map(existingBook, BookDto.class)).thenReturn(new BookDto());

        bookService.update(isbn, updateDto);

        assertEquals(newPublisher, existingBook.getPublisher());
    }

    @Test
    void delete_ShouldCallRepository_WhenExists() {
        String isbn = "123";
        when(bookRepository.existsById(isbn)).thenReturn(true);

        bookService.delete(isbn);

        verify(bookRepository).deleteById(isbn);
    }

    @Test
    void delete_ShouldThrow_WhenNotFound() {
        String isbn = "999";
        when(bookRepository.existsById(isbn)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> bookService.delete(isbn));
        verify(bookRepository, never()).deleteById(any());
    }
}
