package com.example.bookshelf.service;

import com.example.bookshelf.domain.Book;
import com.example.bookshelf.exception.BookNotFoundException;
import com.example.bookshelf.repository.BookRepository;
import com.example.bookshelf.service.mapper.BookMapper;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookServiceImplTest {

    private BookRepository repository;
    private BookMapper mapper;
    private BookServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(BookRepository.class);
        mapper = mock(BookMapper.class);
        service = new BookServiceImpl(repository, mapper);
    }

    @Test
    void findById_returnsDetailsForExistingBook() {
        Book book = new Book(1L, "Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null);
        BookDetailDto dto = new BookDetailDto(1L, "Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null);
        when(repository.findById(1L)).thenReturn(Optional.of(book));
        when(mapper.toDetail(book)).thenReturn(dto);

        BookDetailDto result = service.findById(1L);

        assertThat(result).isEqualTo(dto);
        verify(mapper).toDetail(book);
    }

    @Test
    void findById_throwsNotFoundForMissingBook() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesAndReturnsBookWithAssignedId() {
        BookRequest request = new BookRequest("Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null);
        Book unsaved = new Book(null, "Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null);
        Book saved = new Book(7L, "Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null);
        BookDetailDto dto = new BookDetailDto(7L, "Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null);
        when(mapper.toDomain(request)).thenReturn(unsaved);
        when(repository.save(unsaved)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(dto);

        BookDetailDto result = service.create(request);

        assertThat(result.id()).isEqualTo(7L);
        verify(repository).save(unsaved);
    }

    @Test
    void update_throwsNotFoundWhenBookMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());
        BookRequest request = new BookRequest("X", "Y", BigDecimal.ONE, 2000, "Test", null);

        assertThatThrownBy(() -> service.update(5L, request))
                .isInstanceOf(BookNotFoundException.class);
        verify(repository, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void delete_throwsNotFoundWhenBookMissing() {
        when(repository.deleteById(3L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(3L))
                .isInstanceOf(BookNotFoundException.class);
    }
}
