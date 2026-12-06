package com.example.bookshelf.web;

import com.example.bookshelf.exception.BookNotFoundException;
import com.example.bookshelf.service.BookService;
import com.example.bookshelf.web.dto.BookCardDto;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;
import com.example.bookshelf.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    private static final String VALID_JSON = """
            {"title":"Dune","author":"Frank Herbert","price":9.99,"year":1965,"genre":"Sci-Fi","coverUrl":"https://example.com/dune.jpg"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService service;

    private final BookDetailDto dune = new BookDetailDto(
            1L, "Dune", "Frank Herbert", new BigDecimal("9.99"), 1965, "Sci-Fi", null);

    @Test
    void list_returns200WithArray() throws Exception {
        given(service.findAll()).willReturn(List.of(
                new BookCardDto(1L, "Dune", "Frank Herbert", 1965, "Sci-Fi")));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dune"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void page_returns200WithPageMetadata() throws Exception {
        given(service.findPage(any(), any())).willReturn(new PageDto<>(
                List.of(new BookCardDto(1L, "Dune", "Frank Herbert", 1965, "Sci-Fi")),
                0, 10, 25L, 3));

        mockMvc.perform(get("/api/books/page").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Dune"))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void getById_returns200WithDetails() throws Exception {
        given(service.findById(1L)).willReturn(dune);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Frank Herbert"))
                .andExpect(jsonPath("$.price").value(9.99));
    }

    @Test
    void getById_returns404WithErrorBody() throws Exception {
        given(service.findById(99L)).willThrow(new BookNotFoundException(99L));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Book not found: id=99"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void create_returns201() throws Exception {
        given(service.create(any(BookRequest.class))).willReturn(dune);

        mockMvc.perform(post("/api/books")
                        .contentType("application/json")
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_invalidBody_returns400WithDetails() throws Exception {
        String invalid = """
                {"title":"","author":"Frank Herbert","price":-1,"year":0,"genre":"Sci-Fi"}
                """;

        mockMvc.perform(post("/api/books")
                        .contentType("application/json")
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(3));
    }

    @Test
    void update_returns200() throws Exception {
        given(service.update(anyLong(), any(BookRequest.class))).willReturn(dune);

        mockMvc.perform(put("/api/books/1")
                        .contentType("application/json")
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"));
    }

    @Test
    void update_missingBook_returns404() throws Exception {
        given(service.update(anyLong(), any(BookRequest.class)))
                .willThrow(new BookNotFoundException(42L));

        mockMvc.perform(put("/api/books/42")
                        .contentType("application/json")
                        .content(VALID_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found: id=42"));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_missingBook_returns404() throws Exception {
        doThrow(new BookNotFoundException(2L)).when(service).delete(2L);

        mockMvc.perform(delete("/api/books/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
