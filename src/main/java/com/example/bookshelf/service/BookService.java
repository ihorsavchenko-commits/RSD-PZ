package com.example.bookshelf.service;

import com.example.bookshelf.web.dto.BookCardDto;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;

import java.util.List;

public interface BookService {

    List<BookCardDto> findAll();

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
