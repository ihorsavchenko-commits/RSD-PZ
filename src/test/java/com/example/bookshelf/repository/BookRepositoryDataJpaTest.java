package com.example.bookshelf.repository;

import com.example.bookshelf.domain.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тести шару репозиторію на реальному PostgreSQL (Testcontainers), а не на вбудованій БД.
 * Кожен тест сам готує свої дані з унікальними словами і перевіряє лише їх, тому тести
 * автономні: не залежать від стартового сіда Liquibase і від порядку запуску.
 * @DataJpaTest відкочує транзакцію після кожного тесту.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class BookRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));

    @Autowired
    BookJpaRepository repository;

    @Autowired
    TestEntityManager em;

    private Book save(String title, String author, String genre) {
        // Стовпець search_vector заповнює тригер БД під час INSERT — тут його не чіпаємо.
        return em.persistAndFlush(new Book(null, title, author, BigDecimal.TEN, 2000, genre, null));
    }

    @Test
    void search_findsByWord_notSubstring() {
        save("Zelbrinth Tales", "Mira Sol", "Fantasy");

        assertThat(repository.searchFullText("Zelbrinth"))
                .extracting(Book::getTitle)
                .containsExactly("Zelbrinth Tales");

        // «Zelbrin» — лише частина слова: повнотекстовий пошук її не знаходить (на відміну від LIKE)
        assertThat(repository.searchFullText("Zelbrin")).isEmpty();
    }

    @Test
    void search_multipleWords_narrowsResult() {
        save("Zelbrinth Voyage", "Mira Sol", "Novel");
        save("Zelbrinth Dawn", "Tomas Vel", "Novel");

        List<Book> found = repository.searchFullText("Zelbrinth Voyage");

        assertThat(found).extracting(Book::getTitle).containsExactly("Zelbrinth Voyage");
    }

    @Test
    void search_ranksMoreRelevantFirst() {
        // Спершу менш релевантна книга (менший id), далі — з двома входженнями слова.
        // Якщо б сортування було за id, перша була б менш релевантною; ts_rank має її опустити.
        save("Kobalt Garden", "Ina Roth", "Novel");
        save("Kobalt Kobalt", "Ivo Lind", "Essay");

        List<Book> found = repository.searchFullText("Kobalt");

        assertThat(found).hasSize(2);
        assertThat(found.get(0).getTitle()).isEqualTo("Kobalt Kobalt");
    }

    @Test
    void filterByAuthor_isCaseInsensitive() {
        save("Some Title", "Quendor Vale", "Poetry");

        Page<Book> page = repository.findByAuthorContainingIgnoreCase(
                "quendor", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getAuthor()).isEqualTo("Quendor Vale");
    }

    @Test
    void page_returnsRequestedSize_andTotals() {
        for (int i = 1; i <= 25; i++) {
            save("Pager Book " + i, "Pagerx Writer", "Test");
        }
        em.flush();

        Page<Book> first = repository.findByAuthorContainingIgnoreCase(
                "Pagerx", PageRequest.of(0, 10));
        Page<Book> last = repository.findByAuthorContainingIgnoreCase(
                "Pagerx", PageRequest.of(2, 10));

        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(last.getContent()).hasSize(5);
    }
}
