package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {

    List<Book> findAll();

    Optional<Book> findById(Long id);

    /**
     * Зберігає книгу. Якщо id ще не задано, репозиторій присвоює новий.
     */
    Book save(Book entity);

    boolean deleteById(Long id);
}
