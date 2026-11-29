# Лекция 8 — Student Portal (Spring Boot + Thymeleaf + Spring Security + JWT)

Учебное приложение для управления списком студентов и пользователями с ролями
`USER`, `ADMIN` и `SUPER_ADMIN`. Основа — пример
[lecture8](https://github.com/AliEbraheem-fun/Modern-Programming-Technologies-Code-Examples/tree/main/lecture8)
из курса «Современные технологии программирования».

## Что сделано

| Этап | Что сделано |
|---|---|
| Java | Проект собирается на **JDK 25** (`java.version=25` в `pom.xml`) |
| Фронтенд | Новый интерфейс на Thymeleaf + Bootstrap 5: общий layout и навбар с ролью, вход и регистрация, список студентов с поиском, статистикой, добавлением, редактированием в строке и валидацией, панель управления пользователями, страницы 403/404/500 |
| Безопасность | Включены `@EnableMethodSecurity` и CSRF для форм, закрыты `/users/**` и `/api/users/**` (только SUPER_ADMIN), удаление через POST, регистрация через DTO (роль нельзя подставить), хеш пароля не отдаётся в API |
| Тесты | 64 теста (интеграционные MockMvc + модульные), покрытие JaCoCo **≈74–75%**, порог **72%** проверяется при сборке |
| БД | Схема создаётся миграциями **Liquibase** (`src/main/resources/db/changelog`), Hibernate работает в режиме `validate` |

## Запуск

```bash
./mvnw spring-boot:run          # http://localhost:8080
./mvnw clean verify             # тесты + отчёт о покрытии (target/site/jacoco/index.html)
```

На macOS можно просто дважды кликнуть `run_app.command` или `build_and_test.command`.

Демо-аккаунты (пароль `password`): `superadmin@example.com`, `admin@example.com`, `user@example.com`.

Полезные адреса: Swagger UI — `/swagger-ui/index.html`, консоль H2 — `/h2-console` (JDBC URL `jdbc:h2:mem:testdb`).

## REST API

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@example.com","password":"password"}')
curl -H "Authorization: Bearer $TOKEN" localhost:8080/api/students
```

| Метод и путь | Роли |
|---|---|
| `GET /api/students` | USER, ADMIN, SUPER_ADMIN |
| `GET/POST/PUT/DELETE /api/students/**` | ADMIN, SUPER_ADMIN |
| `GET /api/users`, `PUT /api/users/{id}/role`, `DELETE /api/users/{id}` | SUPER_ADMIN |

## Миграции Liquibase

| Changeset | Что делает |
|---|---|
| `001-create-users` | таблица `users` (уникальный email, роль по умолчанию `USER`) |
| `002-create-students` | таблица `students` |
| `003-students-search-index` | индекс `idx_students_surname_name` |

Новое изменение схемы — новый файл в `db/changelog/changes/` и строка `include` в `db.changelog-master.yaml`.

## Дальше по плану

- логирование (SLF4J/Logback, вместо `System.out`);
- Docker (`Dockerfile` + `docker-compose` с PostgreSQL).
