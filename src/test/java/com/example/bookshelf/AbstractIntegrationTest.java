package com.example.bookshelf;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Базовий клас для інтеграційних тестів із реальним PostgreSQL у Docker (Testcontainers).
 *
 * SINGLETON-контейнер: один статичний контейнер на весь прогін тестів, стартується один раз.
 * @DynamicPropertySource передає його адресу в конфігурацію застосунку. Міграції Liquibase
 * застосовуються при старті контексту, тож схема в тестах така сама, як у реальній БД.
 */
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
