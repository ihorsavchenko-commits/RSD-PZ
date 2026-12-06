package com.example.bookshelf.exception;

/**
 * Книгу з таким id не знайдено. HTTP-статус формує GlobalExceptionHandler.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book not found: id=" + id);
    }
}
