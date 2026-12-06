# requests.md — CRUD для сутності Book

Застосунок стартує на `http://localhost:8080`. Потрібен запущений PostgreSQL (`docker compose up -d`).
Liquibase при старті створює таблицю `books` і додає 20 стартових книг (id 1–20).
Запуск під Java 21:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS; на Linux задайте JAVA_HOME вручну
mvn spring-boot:run                                 # або --server.port=8081
```

## 1. Перелік (GET список) → 200

```bash
curl -i http://localhost:8080/api/books
```

## 2. Один запис (GET за id) → 200

```bash
curl -i http://localhost:8080/api/books/1
```

## 3. Неіснуючий id → 404

```bash
curl -i http://localhost:8080/api/books/999
```

## 4. Створити (POST) → 201

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{ "title": "Inception Notes", "author": "Christopher Nolan", "price": 9.99, "year": 2010, "genre": "Sci-Fi", "coverUrl": "https://example.com/covers/x.jpg" }'
```

## 5. Оновити (PUT) → 200 / 404

```bash
curl -i -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{ "title": "Clean Code (2nd ed.)", "author": "Robert C. Martin", "price": 42.00, "year": 2009, "genre": "Programming", "coverUrl": "https://example.com/covers/clean-code-2.jpg" }'

# неіснуючий id → 404
curl -i -X PUT http://localhost:8080/api/books/999 \
  -H "Content-Type: application/json" \
  -d '{ "title": "X", "author": "Y", "price": 1.00, "year": 2000, "genre": "Test", "coverUrl": "" }'
```

## 5a. Пагінований перелік (page=0 і page=1) → 200

```bash
curl -i "http://localhost:8080/api/books/page?page=0&size=10&sort=price,asc"
curl -i "http://localhost:8080/api/books/page?page=1&size=10&sort=price,asc"
curl -i "http://localhost:8080/api/books/page?author=herbert"
```

У PowerShell використовуйте `curl.exe` і беріть URL у лапки.

## 5b. Повнотекстовий пошук за словом (кілька слів) → 200

```bash
curl -i "http://localhost:8080/api/books/search?q=dune"
curl -i "http://localhost:8080/api/books/search?q=frank%20herbert"
# частина слова не знаходить (на відміну від LIKE): «dun» → []
curl -i "http://localhost:8080/api/books/search?q=dun"
```

## 5c. Фільтр за автором (ignore case) → 200

```bash
curl -i "http://localhost:8080/api/books/page?author=herbert&page=0&size=10"
```

## 6. Видалити (DELETE) → 204 / 404

```bash
curl -i -X DELETE http://localhost:8080/api/books/2

# повторне видалення того самого id → 404
curl -i -X DELETE http://localhost:8080/api/books/2
```
