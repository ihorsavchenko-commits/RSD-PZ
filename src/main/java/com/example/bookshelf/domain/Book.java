package com.example.bookshelf.domain;

import java.math.BigDecimal;

/**
 * Доменна модель книги. Без Spring-анотацій.
 */
public class Book {

    private Long id;
    private String title;
    private String author;
    private BigDecimal price;
    private int year;
    private String genre;
    private String coverUrl;

    public Book(Long id, String title, String author, BigDecimal price,
                int year, String genre, String coverUrl) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.price = price;
        this.year = year;
        this.genre = genre;
        this.coverUrl = coverUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
}
