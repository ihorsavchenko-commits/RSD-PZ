package com.example.bookshelf.web.dto;

import java.util.List;

/**
 * Власний вузький DTO сторінки для відповіді API (замість цілого Spring Page).
 */
public record PageDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
