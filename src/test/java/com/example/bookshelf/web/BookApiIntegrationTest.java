package com.example.bookshelf.web;

import com.example.bookshelf.AbstractIntegrationTest;
import com.example.bookshelf.domain.Book;
import com.example.bookshelf.repository.BookJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційні тести пагінації, сортування і фільтра на реальному PostgreSQL.
 * Кожен тест автономний: перед ним таблицю очищено, дані створює сам тест.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookJpaRepository jpa;

    @BeforeEach
    void cleanDatabase() {
        jpa.deleteAll();
    }

    /** Створює n книг з цінами 1..n і роком 2000+i. */
    private void seedBooks(int n) {
        List<Book> books = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            books.add(new Book(null, "Книга " + i, "Автор " + i,
                    BigDecimal.valueOf(i), 2000 + i, "Genre", null));
        }
        jpa.saveAll(books);
    }

    @Test
    void page_returnsRequestedSizeAndMetadata() throws Exception {
        seedBooks(25);

        mockMvc.perform(get("/api/books/page").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void page_lastPageHoldsRemainingElements() throws Exception {
        seedBooks(25);

        mockMvc.perform(get("/api/books/page").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.page").value(2));
    }

    @Test
    void page_twoDifferentPagesReturnDifferentBooks() throws Exception {
        seedBooks(25);

        mockMvc.perform(get("/api/books/page").param("page", "0").param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(jsonPath("$.content[0].title").value("Книга 1"));

        mockMvc.perform(get("/api/books/page").param("page", "1").param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(jsonPath("$.content[0].title").value("Книга 11"));
    }

    @Test
    void page_sortsByPriceAscending() throws Exception {
        seedBooks(5);

        mockMvc.perform(get("/api/books/page").param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Книга 1"));
    }

    @Test
    void page_sortsByPriceDescending() throws Exception {
        seedBooks(5);

        mockMvc.perform(get("/api/books/page").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Книга 5"));
    }

    @Test
    void page_filtersByAuthorIgnoringCase() throws Exception {
        jpa.saveAll(List.of(
                new Book(null, "Dune", "Frank Herbert", BigDecimal.TEN, 1965, "Sci-Fi", null),
                new Book(null, "Dune Messiah", "Frank Herbert", BigDecimal.TEN, 1969, "Sci-Fi", null),
                new Book(null, "Sapiens", "Yuval Noah Harari", BigDecimal.TEN, 2011, "History", null)
        ));

        mockMvc.perform(get("/api/books/page").param("author", "herbert"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void page_unknownSortFieldReturns400() throws Exception {
        seedBooks(3);

        mockMvc.perform(get("/api/books/page").param("sort", "nonexistent,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
