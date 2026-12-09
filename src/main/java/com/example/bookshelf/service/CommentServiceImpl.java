package com.example.bookshelf.service;

import com.example.bookshelf.domain.Comment;
import com.example.bookshelf.exception.BookNotFoundException;
import com.example.bookshelf.exception.CommentNotFoundException;
import com.example.bookshelf.repository.BookRepository;
import com.example.bookshelf.repository.CommentRepository;
import com.example.bookshelf.web.dto.CommentDto;
import com.example.bookshelf.web.dto.CommentRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Реалізація {@link CommentService}.
 *
 * Узгодженість двох сховищ: перед збереженням коментаря перевіряємо, що книга існує
 * в PostgreSQL (через порт BookRepository). Зовнішнього ключа між Postgres і Mongo немає,
 * тому цю перевірку робить застосунок.
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final BookRepository bookRepository;

    public CommentServiceImpl(CommentRepository commentRepository, BookRepository bookRepository) {
        this.commentRepository = commentRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public List<CommentDto> findByBook(Long bookId) {
        requireBook(bookId);
        return commentRepository.findByBookIdOrderByCreatedAtDesc(bookId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public CommentDto add(Long bookId, CommentRequest request) {
        requireBook(bookId);
        Comment comment = new Comment(null, bookId, request.author(), request.text(), Instant.now());
        return toDto(commentRepository.save(comment));
    }

    @Override
    public void delete(String commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new CommentNotFoundException(commentId);
        }
        commentRepository.deleteById(commentId);
    }

    private void requireBook(Long bookId) {
        if (bookRepository.findById(bookId).isEmpty()) {
            throw new BookNotFoundException(bookId);
        }
    }

    private CommentDto toDto(Comment comment) {
        return new CommentDto(comment.getId(), comment.getAuthor(),
                comment.getText(), comment.getCreatedAt());
    }
}
