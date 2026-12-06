package com.example.bookshelf.service;

import com.example.bookshelf.web.dto.BookCardDto;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;
import com.example.bookshelf.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookService {

    List<BookCardDto> findAll();

    /**
     * Сторінка книг з пагінацією і сортуванням. Якщо author задано, фільтрує за автором.
     */
    PageDto<BookCardDto> findPage(String author, Pageable pageable);

    /** Повнотекстовий пошук за словами; порожній запит дає порожній список. */
    List<BookCardDto> search(String query);

    /**
     * @throws com.example.bookshelf.exception.BookNotFoundException якщо книги немає
     */
    BookDetailDto findById(Long id);

    BookDetailDto create(BookRequest request);

    /**
     * @throws com.example.bookshelf.exception.BookNotFoundException якщо книги немає
     */
    BookDetailDto update(Long id, BookRequest request);

    /**
     * @throws com.example.bookshelf.exception.BookNotFoundException якщо книги немає
     */
    void delete(Long id);
}
