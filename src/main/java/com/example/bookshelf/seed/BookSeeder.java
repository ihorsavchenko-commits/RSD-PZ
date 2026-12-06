package com.example.bookshelf.seed;

import com.example.bookshelf.domain.Book;
import com.example.bookshelf.repository.BookRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Наповнює сховище стартовими книгами при запуску, щоб перелік не був порожнім.
 * Дані додаються в коді, а не через curl.
 */
/**
 * Активний лише у профілі "inmemory". У PostgreSQL стартові дані вставляє Liquibase
 * (changeSet 002), тож цей засів не повинен дублювати їх при кожному запуску.
 */
@Component
@Profile("inmemory")
public class BookSeeder implements ApplicationRunner {

    private final BookRepository repository;

    public BookSeeder(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<Book> seed = List.of(
                new Book(null, "Clean Code", "Robert C. Martin", new BigDecimal("39.90"),
                        2008, "Programming", "https://example.com/covers/clean-code.jpg"),
                new Book(null, "Dune", "Frank Herbert", new BigDecimal("15.50"),
                        1965, "Sci-Fi", "https://example.com/covers/dune.jpg"),
                new Book(null, "Sapiens", "Yuval Noah Harari", new BigDecimal("22.00"),
                        2011, "History", "https://example.com/covers/sapiens.jpg"),
                new Book(null, "The Hobbit", "J. R. R. Tolkien", new BigDecimal("12.75"),
                        1937, "Fantasy", "https://example.com/covers/hobbit.jpg"),
                new Book(null, "Atomic Habits", "James Clear", new BigDecimal("18.30"),
                        2018, "Self-help", "https://example.com/covers/atomic-habits.jpg")
        );
        seed.forEach(repository::save);
    }
}
