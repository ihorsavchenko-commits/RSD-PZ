package com.example.bookshelf.service;

import com.example.bookshelf.web.dto.CommentDto;
import com.example.bookshelf.web.dto.CommentRequest;

import java.util.List;

/**
 * Контракт сервісу коментарів. Контролер залежить від нього (DIP).
 */
public interface CommentService {

    /** Коментарі книги, найновіші спершу. BookNotFoundException, якщо книги немає. */
    List<CommentDto> findByBook(Long bookId);

    /** Додати коментар до книги. BookNotFoundException, якщо книги немає. */
    CommentDto add(Long bookId, CommentRequest request);

    /** Видалити коментар. CommentNotFoundException, якщо його немає. */
    void delete(String commentId);
}
