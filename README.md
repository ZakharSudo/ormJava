# LMS Platform (Учебная платформа на ORM & Hibernate)

## Описание
Учебная платформа для управления курсами, заданиями и тестами. 
Стек: Java 17, Spring Boot 4.2, Hibernate 7, PostgreSQL 17.

## Запуск проекта
1. Убедитесь, что установлен PostgreSQL и создана база данных `lms`.
2. Настройте подключение в `src/main/resources/application.properties`.
3. Запустите `DemoApplication.java` (порт 8086).
4. При первом запуске `DataInitializer` создаст тестовых пользователей, курс, задание и тест.

## Реализованный REST API
* `GET /api/users` — список пользователей
* `POST /api/courses` — создать курс
* `POST /api/courses/{id}/modules` — добавить модуль в курс
* `POST /api/enrollments/student/{studentId}/course/{courseId}` — записать студента
* `POST /api/submissions` — сдать задание
* `PUT /api/submissions/{id}/grade` — оценить задание
* `POST /api/quizzes/{id}/take` — пройти тест

## Тесты
Запускаются командой `mvn clean install`. Реализованы 4 интеграционных теста, проверяющих CRUD, связи Many-to-Many, а также особенности Lazy Loading и JOIN FETCH.
