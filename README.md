# Облік працівників

Курсова робота з дисципліни «Об'єктно-орієнтоване програмування на мові Java», варіант 5.
Виконав: Зборик Антон, група ІН-42/2.

JavaFX-застосунок для роботи з базою даних PostgreSQL: перегляд, додавання, редагування і
видалення працівників та відділів, список працівників із зарплатою вище середньої у відділі,
зміна керівника, статистика відділів, експорт та імпорт JSON.

## Технології

Java 27, JavaFX 26, PostgreSQL 18, JDBC, Gson, Maven.

## Запуск

1. Створити користувача і базу даних:
   ```
   createuser -U postgres -P coursework_user
   createdb -U postgres -O coursework_user coursework
   ```
2. Створити таблиці й тестові дані:
   ```
   psql -U coursework_user -d coursework -f database/pg_init_script.sql
   ```
   У Windows перед цим виконати `set PGCLIENTENCODING=UTF8`.
3. Відкрити проєкт в IntelliJ IDEA і запустити клас `Launcher`.
4. У вікні входу ввести логін і пароль користувача бази даних.
