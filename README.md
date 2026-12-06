# Bookshelf — практичне 1.3 (CRUD сутності Book)

Структура пакетів:

```
com.example.bookshelf
├── domain/              Book (без Spring-анотацій)
├── web/                 BookController
│   └── dto/             BookCardDto, BookDetailDto, BookRequest (record)
├── service/             BookService (інтерфейс), BookServiceImpl
│   └── mapper/          BookMapper
├── repository/          BookRepository (інтерфейс), InMemoryBookRepository
├── exception/           BookNotFoundException (404)
└── seed/                BookSeeder (ApplicationRunner)
```

Запуск: `mvn spring-boot:run` (Java 21). Приклади запитів — у `requests.md`.
