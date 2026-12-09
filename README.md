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

## PostgreSQL, Liquibase і пагінація (практичне 2.3)

Сховище — PostgreSQL у Docker. Схему і стартові дані (20 книг) створює Liquibase
(`src/main/resources/db/changelog`), Hibernate лише перевіряє схему (`ddl-auto: validate`).

Запуск:

```
docker compose up -d     # Docker Desktop має бути запущений
mvn spring-boot:run
```

Пагінований перелік: `GET /api/books/page?page=0&size=10&sort=price,asc&author=herbert`.
Відповідь містить `content`, `page`, `size`, `totalElements`, `totalPages`.

Шари: `BookController` / `BookService` працюють з інтерфейсом `BookRepository`. Реалізація
`JpaBookRepositoryAdapter` (@Primary) делегує до `BookJpaRepository`, тож заміна сховища не
торкнулася сервісу і контролера (DIP). `InMemoryBookRepository` лишився і активний у профілі `inmemory`.

Тести (`mvn test`) піднімають PostgreSQL через Testcontainers, тому Docker має бути запущений.

## Тести та обробка помилок (практичне 1.5)

- `web/GlobalExceptionHandler` (`@RestControllerAdvice`): `BookNotFoundException` → 404, невалідний `@Valid`-запит → 400. Усі помилки повертають єдиний `ErrorResponse` (`status`, `error`, `message`, `details`, `timestamp`).
- Валідація `BookRequest`: `title`, `author`, `genre` — не порожні; `price` — не null і додатний; `year` — додатний.
- `service/BookServiceImplTest` — модульні тести сервісу (Mockito, репозиторій і маппер через `mock`).
- `web/BookControllerTest` — `@WebMvcTest` + `MockMvc` + `jsonPath`.

Запуск тестів (Java 21, Mockito не працює на новіших JDK):

```
mvn test
```

### Звіт про покриття

| Сценарій | Покрито | Тест |
|---|---|---|
| findAll → 200, масив | так | `BookControllerTest.list_returns200WithArray` |
| findById існуючий → 200, деталі | так | unit + `getById_returns200WithDetails` |
| findById неіснуючий → 404 з тілом | так | unit + `getById_returns404WithErrorBody` |
| create → 201 | так | `create_returns201` |
| create невалідний → 400 з переліком | так | `create_invalidBody_returns400WithDetails` |
| update → 200 / 404 | так | `update_returns200`, `update_missingBook_returns404` |
| delete → 204 / 404 | так | `delete_returns204`, `delete_missingBook_returns404` |

Не покрито: тест `InMemoryBookRepository` (він простий, а сервіс тестується з мокованим репозиторієм), тест `BookSeeder` (запускається як `ApplicationRunner`, поза `@WebMvcTest`), повторне видалення вже видаленого id в інтеграційному режимі (покрито лише через мок сервісу).

## Пошук, фільтр і тести репозиторію (практичне 2.5)

- **Пагінація і сортування**: `GET /api/books/page?page=&size=&sort=поле,asc|desc` повертає `PageDto` поверх `Page<Book>`.
- **Повнотекстовий пошук**: `GET /api/books/search?q=...`. Міграція `changes/003-fts-search.yaml` додає стовпець `search_vector` (`tsvector`), GIN-індекс і тригер `BEFORE INSERT OR UPDATE`, що перераховує вектор з `title`, `author`, `genre`. Пошук йде нативним запитом: `search_vector @@ plainto_tsquery('simple', :q)`, сортування за `ts_rank`. Мовна конфігурація `simple`, бо вбудованої для української немає. Стовпець не мапиться в `@Entity`, тож `ddl-auto: validate` його не вимагає.
- **Фільтр за полем**: `author` у `/page`, похідний метод `findByAuthorContainingIgnoreCase`.
- **Тести репозиторію** (`repository/BookRepositoryDataJpaTest`): `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = NONE)` + Testcontainers з `postgres:16-alpine`. Тести автономні: кожен готує свої дані з унікальними словами і перевіряє лише їх. Перевіряються пошук за словом (не підрядком), кілька слів, порядок за релевантністю, фільтр без урахування регістру, розмір сторінки і метадані.

Запуск (потрібен запущений Docker Desktop):

```
docker compose up -d
mvn test
```

Примітка: пошук у `InMemoryBookRepository` (профіль `inmemory`) спрощений: слово має збігатися повністю, без ранжування.

## Коментарі в MongoDB (практичне 2.6)

Книги лишаються в PostgreSQL, а коментарі до книг — документи в MongoDB (колекція `comments`).
Це polyglot persistence: книга має фіксовану структуру, тому їй пасує реляційна база, а коментарі
можуть мати різну форму (вкладені відповіді, оцінки) і пасують документній моделі.

Між книгою і коментарем немає зовнішнього ключа БД: `bookId` — звичайне поле. Перед додаванням
коментаря сервіс перевіряє, що книга існує в PostgreSQL (інакше 404).

Запуск: `docker compose up -d` (піднімає PostgreSQL і MongoDB), потім `mvn spring-boot:run`.

| Метод | Шлях | Призначення |
|---|---|---|
| GET | `/api/books/{id}/comments` | коментарі книги, найновіші спершу |
| POST | `/api/books/{id}/comments` | додати (201; 404, якщо книги немає; 400, якщо порожні поля) |
| DELETE | `/api/comments/{commentId}` | видалити (204; 404, якщо немає) |

Тест `web/CommentApiIntegrationTest` запускає PostgreSQL і MongoDB у Testcontainers; потрібен Docker.
