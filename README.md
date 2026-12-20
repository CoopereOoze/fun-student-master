# fun-student — REST API учёта студентов

Spring Boot 4, Java 21, PostgreSQL, JWT. Клиент на JavaFX — в репозитории Java_Front-main.

## Запуск

### Вариант 1. Через Docker 
```bash
docker compose up --build     
docker compose down            
```

### Вариант 2. Локально
1. Создать базу `students_db` в PostgreSQL (логин/пароль postgres/postgres).
2. `mvn spring-boot:run`


## Учётные записи
| Email | Пароль | Роль |
|---|---|---|
| superadmin@example.com | superAdmin | SUPER_ADMIN — управление пользователями |
| admin@example.com | admin | ADMIN — добавление, изменение, удаление студентов |
| teacher@example.com | teacher | TEACHER — только просмотр |

## Миграции (Flyway)
Таблицы создаются не Hibernate, а SQL-скриптами из `src/main/resources/db/migration`:
- `V1__create_tables.sql` — таблицы students, users, user_roles;
- `V2__insert_students.sql` — пять студентов, если таблица пустая.


## Логирование
Настройка — `src/main/resources/logback-spring.xml`. Сообщения пишутся в консоль и в файл
`logs/student.log` В журнал попадают вход пользователей,
добавление/изменение/удаление студентов и пользователей, отклонённые токены и ошибки.

## Swagger
http://localhost:8080/swagger-ui.html — список всех адресов API. Выполните POST `/api/v1/auth/login` для просмотра защищенных

## Тесты
```bash
mvn test
```
- `StudentServiceTest`, `UserServiceTest` — модульные тесты 
- `ApiIntegrationTest` — всё приложение 
