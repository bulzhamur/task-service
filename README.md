# Task Service

REST API сервис для управления задачами. Построен на Spring Boot 3 с реактивным стеком (WebFlux).

## Требования

- Java 21
- PostgreSQL 14+
- Maven 3.8+

## Быстрый старт

### 1. Настройка PostgreSQL

Создайте базу данных:

```sql
CREATE DATABASE taskdb;
```

### 2. Конфигурация

Настройки в `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/taskdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Сборка и запуск

```bash
# Сборка
mvn clean package -DskipTests

# Запуск
mvn spring-boot:run
```

Приложение запустится на `http://localhost:8080`.

## API Эндпоинты

| Метод   | URL                          | Описание                    |
|---------|------------------------------|------------------------------|
| GET     | /api/tasks                  | Список задач (пагинация)    |
| GET     | /api/tasks/{id}             | Получить задачу по ID       |
| POST    | /api/tasks                  | Создать задачу              |
| PUT     | /api/tasks/{id}             | Обновить задачу             |
| PATCH   | /api/tasks/{id}/status      | Обновить статус задачи      |
| DELETE  | /api/tasks/{id}             | Удалить задачу              |

### Примеры запросов

**Создать задачу:**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Новая задача",
    "description": "Описание задачи",
    "status": "NEW"
  }'
```

**Получить все задачи:**
```bash
curl http://localhost:8080/api/tasks?page=0&size=20
```

**Обновить статус:**
```bash
curl -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}'
```

## Статусы задач

- `NEW` — новая
- `IN_PROGRESS` — в работе
- `DONE` — выполнена
- `CANCELLED` — отменена

## Миграции

Миграции БД выполняются автоматически через Flyway при запуске (таблица `tasks`).
