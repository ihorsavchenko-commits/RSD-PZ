package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища книг. Сервіс і контролер залежать лише від цього інтерфейсу (DIP):
 * реалізацію (in-memory чи JPA) можна змінити без їх змін.
 */
public interface BookRepository {

    List<Book> findAll();

    Optional<Book> findById(Long id);

    /**
     * Зберігає книгу. Якщо id ще не задано, репозиторій присвоює новий.
     */
    Book save(Book entity);

    boolean deleteById(Long id);

    /** Сторінка книг із пагінацією і сортуванням (Pageable). */
    Page<Book> findAll(Pageable pageable);

    /** Сторінка книг, автор яких містить рядок (без урахування регістру). */
    Page<Book> findByAuthorContaining(String author, Pageable pageable);

    /** Книги, що містять усі слова запиту, відсортовані за релевантністю. */
    List<Book> searchFullText(String query);
}
