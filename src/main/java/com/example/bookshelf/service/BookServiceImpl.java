package com.example.bookshelf.service;

import com.example.bookshelf.domain.Book;
import com.example.bookshelf.exception.BookNotFoundException;
import com.example.bookshelf.repository.BookRepository;
import com.example.bookshelf.service.mapper.BookMapper;
import com.example.bookshelf.web.dto.BookCardDto;
import com.example.bookshelf.web.dto.BookDetailDto;
import com.example.bookshelf.web.dto.BookRequest;
import com.example.bookshelf.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository repository;
    private final BookMapper mapper;

    public BookServiceImpl(BookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<BookCardDto> findAll() {
        return repository.findAll().stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public PageDto<BookCardDto> findPage(String author, Pageable pageable) {
        Page<Book> page = (author == null || author.isBlank())
                ? repository.findAll(pageable)
                : repository.findByAuthorContaining(author.trim(), pageable);
        List<BookCardDto> content = page.getContent().stream()
                .map(mapper::toCard)
                .toList();
        return new PageDto<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public List<BookCardDto> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(query.trim()).stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public BookDetailDto findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDetail)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @Override
    public BookDetailDto create(BookRequest request) {
        Book saved = repository.save(mapper.toDomain(request));
        return mapper.toDetail(saved);
    }

    @Override
    public BookDetailDto update(Long id, BookRequest request) {
        if (repository.findById(id).isEmpty()) {
            throw new BookNotFoundException(id);
        }
        Book updated = mapper.toDomain(request);
        updated.setId(id);
        return mapper.toDetail(repository.save(updated));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
    }
}
