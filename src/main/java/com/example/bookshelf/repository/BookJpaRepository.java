package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data інтерфейс. Ім'я похідного методу створює запит автоматично.
 */
public interface BookJpaRepository extends JpaRepository<Book, Long> {

    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);
}
