# fun-student — REST API учёта студентов

Spring Boot 4, Java 21, PostgreSQL, JWT. Клиент на JavaFX — в репозитории Java_Front-main.

## Запуск

### Вариант 1. Через Docker (ничего, кроме Docker Desktop, не нужно)
```bash
docker compose up --build      # собрать и запустить сервер + базу
docker compose down            # остановить (данные базы сохраняются)
```
Сервер: http://localhost:8080, база PostgreSQL снаружи доступна на порту 5434.

### Вариант 2. Локально
1. Создать базу `students_db` в PostgreSQL (логин/пароль postgres/postgres).
2. `mvn spring-boot:run`

Адрес базы можно поменять переменными окружения `DB_URL`, `DB_USER`, `DB_PASSWORD`.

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

Flyway запоминает выполненные скрипты в таблице `flyway_schema_history` и выполняет только новые.
Hibernate работает в режиме `ddl-auto: validate` — только проверяет, что сущности совпадают с таблицами.
Старая база, где таблицы раньше создавал Hibernate (`ddl-auto: update`), тоже подходит: данные сохраняются
(`baseline-on-migrate` + `CREATE TABLE IF NOT EXISTS`).

id студентов идут блоками по 50 (1, 51, 101 …): так работает последовательность `students_seq`,
из которой Hibernate берёт номера сразу пачкой.

## Логирование
Настройка — `src/main/resources/logback-spring.xml`. Сообщения пишутся в консоль и в файл
`logs/student.log` (каждый день новый файл, хранятся 14 дней). В журнал попадают вход пользователей,
добавление/изменение/удаление студентов и пользователей, отклонённые токены и ошибки.

## Swagger
http://localhost:8080/swagger-ui.html — список всех адресов API. Выполните POST `/api/v1/auth/login`,
скопируйте `token`, нажмите **Authorize** и вставьте его — после этого можно вызывать защищённые адреса.

## Тесты
```bash
mvn test
```
- `StudentServiceTest`, `UserServiceTest` — модульные тесты сервисов (Mockito, без базы);
- `ApiIntegrationTest` — всё приложение на встроенной базе H2 с теми же миграциями: вход, права ролей,
  добавление/изменение/удаление студента, ошибки 404 и 400, доступность Swagger.
