package com.example.bookshelf.web;

import com.example.bookshelf.service.CommentService;
import com.example.bookshelf.web.dto.CommentDto;
import com.example.bookshelf.web.dto.CommentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API коментарів до книг (MongoDB).
 *
 *   GET    /api/books/{id}/comments   → коментарі книги, найновіші спершу
 *   POST   /api/books/{id}/comments   → додати (201; 404, якщо книги немає)
 *   DELETE /api/comments/{commentId}  → видалити (204; 404, якщо немає)
 */
@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/api/books/{id}/comments")
    public List<CommentDto> list(@PathVariable Long id) {
        return commentService.findByBook(id);
    }

    @PostMapping("/api/books/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto add(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return commentService.add(id, request);
    }

    @DeleteMapping("/api/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable String commentId) {
        commentService.delete(commentId);
        return ResponseEntity.noContent().build();
    }
}
