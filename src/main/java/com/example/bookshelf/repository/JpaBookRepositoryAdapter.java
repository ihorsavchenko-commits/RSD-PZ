package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Адаптер: реалізує контракт {@link BookRepository} через Spring Data {@link BookJpaRepository}.
 * Завдяки йому сервіс і контролер не знають, що сховище тепер PostgreSQL (DIP).
 */
@Repository
@Primary
public class JpaBookRepositoryAdapter implements BookRepository {

    private final BookJpaRepository jpa;

    public JpaBookRepositoryAdapter(BookJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Book> findAll() {
        return jpa.findAll();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Book save(Book entity) {
        return jpa.save(entity);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }

    @Override
    public Page<Book> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Book> findByAuthorContaining(String author, Pageable pageable) {
        return jpa.findByAuthorContainingIgnoreCase(author, pageable);
    }

    @Override
    public List<Book> searchFullText(String query) {
        return jpa.searchFullText(query);
    }
}
