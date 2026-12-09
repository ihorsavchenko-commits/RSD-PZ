package com.example.bookshelf.exception;

/**
 * Коментаря з таким id немає. HTTP-статус формує GlobalExceptionHandler.
 */
public class CommentNotFoundException extends RuntimeException {

    public CommentNotFoundException(String id) {
        super("Comment not found: id=" + id);
    }
}
