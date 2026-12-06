package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Реалізація сховища в пам'яті. Активна лише у профілі "inmemory".
 * Примітка: сортування через Pageable тут не застосовується (лише пагінація), повне
 * сортування працює у JPA-реалізації.
 */
@Repository
@Profile("inmemory")
public class InMemoryBookRepository implements BookRepository {

    private final Map<Long, Book> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Book save(Book entity) {
        if (entity.getId() == null) {
            entity.setId(sequence.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public Page<Book> findAll(Pageable pageable) {
        return toPage(new ArrayList<>(storage.values()), pageable);
    }

    @Override
    public Page<Book> findByAuthorContaining(String author, Pageable pageable) {
        String needle = author.toLowerCase(Locale.ROOT);
        List<Book> matches = storage.values().stream()
                .filter(b -> b.getAuthor() != null
                        && b.getAuthor().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
        return toPage(new ArrayList<>(matches), pageable);
    }

    /**
     * Спрощена імітація FTS: книга підходить, якщо кожне слово запиту є окремим словом
     * у title/author/genre (не підрядком). Без ранжування, порядок за id.
     */
    @Override
    public List<Book> searchFullText(String query) {
        List<String> words = Arrays.stream(query.toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(w -> !w.isBlank())
                .toList();
        return storage.values().stream()
                .sorted(Comparator.comparing(Book::getId))
                .filter(b -> {
                    Set<String> tokens = tokenize(b.getTitle(), b.getAuthor(), b.getGenre());
                    return !words.isEmpty() && tokens.containsAll(words);
                })
                .toList();
    }

    private static Set<String> tokenize(String... parts) {
        Set<String> tokens = new HashSet<>();
        for (String part : parts) {
            if (part != null) {
                Arrays.stream(part.toLowerCase(Locale.ROOT).split("\\W+"))
                        .filter(t -> !t.isBlank())
                        .forEach(tokens::add);
            }
        }
        return tokens;
    }

    private static Page<Book> toPage(List<Book> all, Pageable pageable) {
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }
}
