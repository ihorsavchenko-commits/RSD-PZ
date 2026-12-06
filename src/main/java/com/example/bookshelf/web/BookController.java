package com.example.bookshelf.web;

import com.example.bookshelf.service.BookService;
import com.example.bookshelf.web.dto.BookCardDto;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;
import com.example.bookshelf.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookCardDto> list() {
        return service.findAll();
    }

    /**
     * Пагінований перелік: /api/books/page?page=0&size=10&sort=price,asc&author=Herbert
     * Параметри page/size/sort збирає Spring у Pageable. author — необов'язковий фільтр.
     */
    @GetMapping("/page")
    public PageDto<BookCardDto> page(
            @RequestParam(required = false) String author,
            Pageable pageable) {
        return service.findPage(author, pageable);
    }

    /**
     * Повнотекстовий пошук: /api/books/search?q=dune messiah. Знаходить за словом (не підрядком),
     * кілька слів звужують результат, порядок за релевантністю. Оголошено раніше за /{id}:
     * сталий сегмент перед змінним.
     */
    @GetMapping("/search")
    public List<BookCardDto> search(@RequestParam(required = false) String q) {
        return service.search(q);
    }

    @GetMapping("/{id}")
    public BookDetailDto get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDetailDto create(@Valid @RequestBody BookRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public BookDetailDto update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
