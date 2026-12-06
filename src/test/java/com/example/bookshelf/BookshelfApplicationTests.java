package com.example.bookshelf;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Перевірка, що застосунок стартує з PostgreSQL: Liquibase створює схему, а Hibernate
 * (ddl-auto=validate) успішно звіряє її з сутністю Book.
 */
@SpringBootTest
class BookshelfApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
    }
}
