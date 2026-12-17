# Library Management

REST API для системы управления библиотекой: каталог книг, авторы и категории, пользователи с ролями, выдача и возврат книг. Учебный проект СПбГЭТУ «ЛЭТИ» (кафедра САПР), разработан поэтапно за пять практических работ.

## Возможности

- Каталог книг: CRUD, поиск по названию без учёта регистра, список доступных книг.
- Авторы и категории.
- Пользователи: регистрация, роли `USER` и `ADMIN`, пароли хранятся в виде BCrypt-хеша.
- Выдача и возврат книг: контроль количества доступных экземпляров, запрет повторной выдачи одной книги одному пользователю, срок по умолчанию 14 дней, учёт просроченных выдач.
- Аутентификация по email и паролю, сессия, разграничение доступа по ролям.
- Единый формат ошибок и валидация входных данных.
- 79 автоматических тестов (unit, репозитории, integration).

## Технологии

| Область | Инструменты |
|---|---|
| Язык и платформа | Java 21, Spring Boot 4.1.2 |
| Данные | Spring Data JPA, Hibernate, PostgreSQL 16 |
| Безопасность | Spring Security, BCrypt |
| Валидация | Jakarta Bean Validation |
| Сборка | Maven (Maven Wrapper) |
| Тесты | JUnit 5, Mockito, MockMvc, Spring Security Test, H2 |
| Прочее | Lombok |

## Архитектура

Классическая слоистая архитектура:

```
controller  ->  service  ->  repository  ->  PostgreSQL
    |              |
   DTO         entity + исключения
```

- `controller`: REST-контроллеры, принимают и отдают DTO, сущности наружу не выходят.
- `service`: интерфейсы и реализации, вся бизнес-логика и транзакции.
- `repository`: интерфейсы Spring Data JPA.
- `entity`: JPA-сущности `Book`, `Author`, `Category`, `User`, `Loan`, перечисления `Role` и `LoanStatus`.
- `dto`: объекты запросов и ответов (пароль в ответы не попадает).
- `exception`: `ResourceNotFoundException` (404), `DuplicateResourceException` (409), `BusinessRuleException` (409) и `GlobalExceptionHandler`.
- `config`: `SecurityConfig`, `CustomUserDetailsService`, `DataLoader` (тестовые данные).

## Быстрый старт

### Требования

- JDK 21
- PostgreSQL 16

### 1. База данных

```sql
CREATE USER library WITH PASSWORD '<ваш_пароль>';
CREATE DATABASE library_db OWNER library;
```

### 2. Настройки

В `src/main/resources/application.properties` укажите свои параметры подключения:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library_db
spring.datasource.username=library
spring.datasource.password=<ваш_пароль>
```

Таблицы создаются автоматически (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Запуск

```bash
git clone https://github.com/pshleynikov/library-management.git
cd library-management
./mvnw spring-boot:run
```

Приложение стартует на `http://localhost:8080`. Если база пустая, `DataLoader` создаёт демонстрационные данные: категории, авторов, книги и двух пользователей.

### Демо-пользователи

| Email | Пароль | Роль |
|---|---|---|
| admin@library.com | password123 | ADMIN |
| librarian@library.com | password123 | USER |

Эти учётные записи только для локальной разработки.

## API

Авторизация: сначала `POST /api/auth/login`, дальше запросы выполняются в рамках сессии (cookie `JSESSIONID`).

| Метод | Путь | Описание | Доступ |
|---|---|---|---|
| POST | `/api/auth/login` | Вход по email и паролю | все |
| POST | `/api/auth/logout` | Выход | все |
| POST | `/api/users` | Регистрация (роль всегда `USER`) | все |
| GET, PUT, DELETE | `/api/users`, `/api/users/{id}` | Управление пользователями | ADMIN |
| GET | `/api/books`, `/api/books/{id}` | Список и получение книги | авторизованные |
| GET | `/api/books/search?title=` | Поиск по названию | авторизованные |
| GET | `/api/books/available` | Книги с доступными экземплярами | авторизованные |
| POST, PUT, DELETE | `/api/books`, `/api/books/{id}` | Создание, изменение, удаление книги | ADMIN |
| GET, POST, PUT, DELETE | `/api/authors`, `/api/categories` | Авторы и категории (чтение: авторизованные, изменение: ADMIN) | см. таблицу |
| GET, POST | `/api/loans`, `/api/loans/{id}` | Просмотр и оформление выдачи | авторизованные |
| PUT | `/api/loans/{id}/return` | Возврат книги | авторизованные |

### Коды ответов

| Код | Когда |
|---|---|
| 200, 201, 204 | Успех, создание, удаление |
| 400 | Ошибка валидации входных данных |
| 401 | Не выполнен вход или неверный email или пароль |
| 403 | Недостаточно прав |
| 404 | Сущность не найдена |
| 409 | Дубликат (ISBN, email) или нарушение бизнес-правила (нет свободных копий, книга уже выдана) |

Пример запроса:

```bash
curl -c cookies.txt -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@library.com","password":"password123"}'

curl -b cookies.txt http://localhost:8080/api/books
```

## Тестирование

```bash
./mvnw test
```

Тесты идут на отдельном профиле `test` с in-memory БД H2, рабочая PostgreSQL не затрагивается. Каждый тест выполняется в транзакции с откатом.

| Уровень | Что проверяется | Тестов |
|---|---|---|
| Unit (Mockito) | `BookService`, `UserService`, `LoanService` | 36 |
| Репозитории (H2) | Запросы `BookRepository`, `UserRepository`, `LoanRepository` | 15 |
| Integration (MockMvc) | Контроллеры вместе с Security, валидацией и обработкой ошибок | 27 |
| Контекст | Загрузка приложения | 1 |
| **Итого** | | **79** |

## Структура проекта

```
src/
├── main/
│   ├── java/com/pavel/library_management/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   └── resources/application.properties
└── test/
    ├── java/com/pavel/library_management/
    │   ├── controller/
    │   ├── repository/
    │   └── service/
    └── resources/application-test.properties
```

## История разработки

Каждый этап зафиксирован тегом:

| Тег | Содержание |
|---|---|
| [practice-1](https://github.com/НИК/library-management/tree/practice-1) | Проект, JPA-сущности, связи |
| [practice-2](https://github.com/НИК/library-management/tree/practice-2) | Репозитории, сервисный слой, начальные данные |
| [practice-3](https://github.com/НИК/library-management/tree/practice-3) | DTO, REST-контроллеры, валидация, обработка ошибок |
| [practice-4](https://github.com/НИК/library-management/tree/practice-4) | Spring Security, роли, аутентификация |
| [practice-5](https://github.com/НИК/library-management/tree/practice-5) | Unit- и integration-тесты |

## Автор

ФИО, группа 4354, СПбГЭТУ «ЛЭТИ», кафедра САПР.
Преподаватель: Кулагин М.В.