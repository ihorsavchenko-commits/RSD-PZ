package com.example.bookshelf.service.mapper;

import com.example.bookshelf.domain.Book;
import com.example.bookshelf.web.dto.BookCardDto;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;
import org.springframework.stereotype.Component;

/**
 * Мапінг між доменною моделлю та DTO. Окремо від сервісу (єдина відповідальність).
 */
@Component
public class BookMapper {

    public BookCardDto toCard(Book entity) {
        return new BookCardDto(
                entity.getId(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getYear(),
                entity.getGenre()
        );
    }

    public BookDetailDto toDetail(Book entity) {
        return new BookDetailDto(
                entity.getId(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getPrice(),
                entity.getYear(),
                entity.getGenre(),
                entity.getCoverUrl()
        );
    }

    /**
     * id не встановлюється: його задає репозиторій (або сервіс при оновленні).
     */
    public Book toDomain(BookRequest request) {
        return new Book(
                null,
                request.title(),
                request.author(),
                request.price(),
                request.year(),
                request.genre(),
                request.coverUrl()
        );
    }
}
