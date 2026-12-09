package com.example.bookshelf.web;

import com.example.bookshelf.AbstractIntegrationTest;
import com.example.bookshelf.repository.CommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційні тести коментарів на реальних PostgreSQL і MongoDB (Testcontainers).
 *
 * Mongo — singleton-контейнер, як і PostgreSQL у базовому класі. Тести автономні:
 * перед кожним очищаємо колекцію, кожен тест створює свої дані й перевіряє лише їх.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CommentApiIntegrationTest extends AbstractIntegrationTest {

    static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7"));

    static {
        MONGO.start();
    }

    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", MONGO::getReplicaSetUrl);
    }

    /** Книга з id=1 є у стартових даних Liquibase (002-seed-books). */
    private static final long EXISTING_BOOK_ID = 1L;
    private static final long MISSING_BOOK_ID = 999_999L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    void cleanCollection() {
        commentRepository.deleteAll();
    }

    @Test
    void addAndList_returnsNewestFirst() throws Exception {
        addComment(EXISTING_BOOK_ID, "Ann", "first");
        Thread.sleep(5); // Mongo зберігає мілісекунди: без паузи порядок може бути невизначеним
        addComment(EXISTING_BOOK_ID, "Bob", "second");

        mockMvc.perform(get("/api/books/" + EXISTING_BOOK_ID + "/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].text").value("second"))
                .andExpect(jsonPath("$[1].text").value("first"));
    }

    @Test
    void add_toMissingBook_returns404_andStoresNothing() throws Exception {
        mockMvc.perform(post("/api/books/" + MISSING_BOOK_ID + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Ann\",\"text\":\"hi\"}"))
                .andExpect(status().isNotFound());

        assertThat(commentRepository.count()).isZero();
    }

    @Test
    void add_blankText_returns400() throws Exception {
        mockMvc.perform(post("/api/books/" + EXISTING_BOOK_ID + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Ann\",\"text\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void delete_existingComment_returns204_thenMissing_returns404() throws Exception {
        String id = addComment(EXISTING_BOOK_ID, "Ann", "to delete");

        mockMvc.perform(delete("/api/comments/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/comments/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    /** Додає коментар через API і повертає його id. */
    private String addComment(long bookId, String author, String text) throws Exception {
        String body = mockMvc.perform(post("/api/books/" + bookId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"" + author + "\",\"text\":\"" + text + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int start = body.indexOf("\"id\":\"") + 6;
        return body.substring(start, body.indexOf('"', start));
    }
}
