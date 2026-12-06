package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data інтерфейс. Ім'я похідного методу створює запит автоматично.
 */
public interface BookJpaRepository extends JpaRepository<Book, Long> {

    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

    /**
     * Повнотекстовий пошук за словами. FTS немає в JPQL, тому запит нативний.
     * plainto_tsquery розбиває запит на слова і з'єднує їх логічним «І»;
     * оператор @@ перевіряє відповідність, ts_rank сортує за релевантністю.
     * Стовпець search_vector у сутність не мапиться, його заповнює тригер у БД.
     */
    @Query(value = """
            SELECT * FROM books
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Book> searchFullText(@Param("q") String q);
}
