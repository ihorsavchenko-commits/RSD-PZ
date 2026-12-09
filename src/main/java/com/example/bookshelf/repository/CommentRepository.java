package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * Репозиторій коментарів на MongoDB. CRUD-реалізацію генерує Spring Data MongoDB.
 * ID — String, бо _id документа є рядком.
 */
public interface CommentRepository extends MongoRepository<Comment, String> {

    /** Похідний метод: коментарі однієї книги, найновіші спершу. */
    List<Comment> findByBookIdOrderByCreatedAtDesc(Long bookId);
}
