# lecture8 student portal

Spring Boot приложение со списком студентов и пользователями (роли USER, ADMIN, SUPER_ADMIN).
Основа взята из примера lecture8 курса Modern Programming Technologies.

Что добавил:
- новый интерфейс на Thymeleaf + Bootstrap
- проверку ролей и CSRF
- тесты (покрытие около 74%, JaCoCo)
- миграции Liquibase

Запуск:

```
./mvnw spring-boot:run
```


Демо-аккаунты (пароль `password`): `superadmin@example.com`, `admin@example.com`, `user@example.com`.


## REST API

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@example.com","password":"password"}')
curl -H "Authorization: Bearer $TOKEN" localhost:8080/api/students
```

Тестовые пользователи (пароль `password`): superadmin@example.com, admin@example.com, user@example.com

## Миграции Liquibase

| Changeset | Что делает |
|---|---|
| `001-create-users` | таблица `users` (уникальный email, роль по умолчанию `USER`) |
| `002-create-students` | таблица `students` |
| `003-students-search-index` | индекс `idx_students_surname_name` |


## Дальше 

- логирование (SLF4J/Logback, вместо `System.out`);
- Docker (`Dockerfile` + `docker-compose` с PostgreSQL).
