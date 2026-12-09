package com.example.bookshelf.web.dto;

import java.time.Instant;

/**
 * Вихідний DTO коментаря. Назовні віддаємо DTO, а не документ Mongo.
 */
public record CommentDto(
        String id,
        String author,
        String text,
        Instant createdAt
) {
}
