package com.example.bookshelf.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Коментар до книги: документ MongoDB, колекція "comments" (практичне 2.6).
 *
 * bookId — звичайне поле зі значенням id книги з PostgreSQL, НЕ зовнішній ключ:
 * між сховищами немає зв'язку на рівні БД, узгодженість забезпечує сервіс.
 */
@Document("comments")
public class Comment {

    /** _id документа в Mongo (рядок). */
    @Id
    private String id;

    /** Зв'язок з книгою (id із PostgreSQL). */
    private Long bookId;

    private String author;
    private String text;

    /** Час створення; за ним сортуємо «найновіші спершу». */
    private Instant createdAt;

    public Comment() {
    }

    public Comment(String id, Long bookId, String author, String text, Instant createdAt) {
        this.id = id;
        this.bookId = bookId;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
