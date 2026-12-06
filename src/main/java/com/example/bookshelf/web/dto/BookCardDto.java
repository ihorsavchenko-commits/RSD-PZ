package com.example.bookshelf.web.dto;

/**
 * Картка книги для переліку (GET /api/books).
 */
public record BookCardDto(
        Long id,
        String title,
        String author,
        int year,
        String genre
) {
}
