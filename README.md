# Book REST API

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor-2.3.12-087CFA?style=for-the-badge&logo=ktor&logoColor=white)
![JVM](https://img.shields.io/badge/JVM-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.5-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![JSON](https://img.shields.io/badge/JSON-kotlinx.serialization-000000?style=for-the-badge&logo=json&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit%205-tests-25A162?style=for-the-badge&logo=junit5&logoColor=white)

Book REST API — это небольшой сервер на `Ktor` для управления списком книг.
Проект реализует полный CRUD для одной сущности, хранит данные в памяти, автоматически создаёт `id`, работает с JSON и корректно обрабатывает ошибки через HTTP статус-коды.

Сервер решает простую задачу управления коллекцией книг:

- какие книги сейчас есть в системе;
- как добавить новую запись;
- как получить одну книгу по `id`;
- как изменить существующую запись;
- как удалить книгу;
- как обрабатывать неверные данные и отсутствующие записи.

## Основная сущность

В проекте используется сущность `Book`.

Поля модели:

- `id` — уникальный идентификатор книги;
- `title` — название книги;
- `author` — автор;
- `year` — год издания;
- `genre` — жанр;
- `available` — доступна ли книга.

Для входных данных используется отдельная модель `BookRequest`, а для ошибок — `ErrorResponse`.

## Основные возможности

### CRUD операции

- получение всех книг;
- получение книги по `id`;
- создание новой книги;
- обновление книги;
- удаление книги.

### Работа с JSON

- сериализация и десериализация через `kotlinx.serialization`;
- модели помечены аннотацией `@Serializable`;
- подключён `ContentNegotiation` plugin.

### Обработка ошибок

- `400 Bad Request` при невалидных данных;
- `404 Not Found`, если книга не найдена;
- `500 Internal Server Error` для непредвиденных ошибок;
- понятные JSON-ответы с текстом ошибки через `StatusPages`.

### Валидация

Проверяется:

- `title` не должен быть пустым;
- `author` не должен быть пустым;
- `genre` не должен быть пустым;
- `year` должен быть в диапазоне от `1450` до текущего года;
- `id` в пути должен быть целым положительным числом.

### Логирование

- подключён `CallLogging`;
- запросы логируются на уровне `INFO`.

## API

Сервер поднимает маршруты для работы с книгами.

### Получить все книги

`GET /books`

Пример ответа:

```json
[
  {
    "id": 1,
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "year": 2008,
    "genre": "Programming",
    "available": true
  }
]
```

### Получить книгу по id

`GET /books/{id}`

### Создать книгу

`POST /books`

Пример тела запроса:

```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "year": 2008,
  "genre": "Programming",
  "available": true
}
```

### Обновить книгу

`PUT /books/{id}`

### Удалить книгу

`DELETE /books/{id}`

## HTTP статусы

Проект использует стандартные коды ответа:

- `200 OK` — успешное чтение или обновление;
- `201 Created` — запись успешно создана;
- `204 No Content` — запись успешно удалена;
- `400 Bad Request` — ошибка валидации или неверный JSON;
- `404 Not Found` — книга не найдена;
- `500 Internal Server Error` — внутренняя ошибка сервера.

## Архитектура проекта

Проект специально сделан с разделением на части.

Используются следующие каталоги:

- `models` — модели данных и модели ответов;
- `repository` — хранение данных в памяти;
- `routes` — REST маршруты;
- `plugins` — настройка Ktor plugins;
- `validation` — пользовательские исключения.

Высокоуровневый поток работы выглядит так:

1. клиент отправляет HTTP-запрос;
2. маршрут принимает запрос;
3. входные данные десериализуются из JSON;
4. данные проходят валидацию;
5. репозиторий выполняет нужную CRUD-операцию;
6. сервер возвращает JSON-ответ и нужный HTTP статус-код;
7. ошибки обрабатываются через `StatusPages`.

## Хранение данных

Данные в проекте не записываются в базу данных.
Все книги хранятся в памяти в `ConcurrentHashMap`.

Для генерации идентификаторов используется `AtomicInteger`.

Это означает:

- после перезапуска сервера данные очищаются;
- проект подходит для учебной демонстрации REST API;
- логика CRUD при этом реализована полностью.

## Стек технологий

### Backend

- `Kotlin`
- `Ktor`
- `Netty`
- `kotlinx.serialization`
- `CallLogging`
- `ContentNegotiation`
- `StatusPages`

### Сборка и тестирование

- `Gradle`
- `JUnit 5`
- `Ktor Test Host`

## Запуск проекта

Основной запуск:

```powershell
.\gradlew.bat run
```

После запуска сервер доступен по адресу:

- `http://localhost:8080`

## Тестирование

Для проекта написаны тесты на:

- создание книги;
- получение книги по `id`;
- обновление книги;
- удаление книги;
- обработку неправильного тела запроса;
- обработку некорректного `id`.

Запуск тестов:

```powershell
.\gradlew.bat test
```

## Структура репозитория

```text
src/
├── main/
│   └── kotlin/
│       └── com/example/
│           ├── models/
│           ├── plugins/
│           ├── repository/
│           ├── routes/
│           ├── validation/
│           ├── Application.kt
│           └── Main.kt
└── test/
    └── kotlin/
        └── com/example/
            └── BookRoutesTest.kt
```

## Что можно улучшить дальше

Если развивать проект дальше, можно добавить:

- подключение базы данных;
- Swagger / OpenAPI;
- поиск и фильтрацию книг;
- пагинацию;
- Docker-конфигурацию;
- разделение на service layer;
- авторизацию пользователей.
