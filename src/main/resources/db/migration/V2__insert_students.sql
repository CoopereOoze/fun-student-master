-- Миграция 2: начальные записи студентов (только если таблица пустая).
-- Пользователей создаёт AppInitializer, потому что их пароли нужно захешировать.
INSERT INTO students (id, name, surname)
SELECT nextval('students_seq'), t.name, t.surname
FROM (VALUES ('Michail', 'Ivanov'),
             ('Petr', 'Semenov'),
             ('Sergey', 'Boroda'),
             ('Ekaterina', 'Sidorova'),
             ('Dmitry', 'Alexandrov')) AS t (name, surname)
WHERE NOT EXISTS (SELECT 1 FROM students);
