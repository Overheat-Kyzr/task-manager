# Backend

Java 21, Spring Boot, PostgreSQL, jOOQ и Liquibase

## Запуск в Docker

Из корня проекта:

```bash
docker compose up -d --build db backend
```

Бэкенд: http://localhost:8080
Запуск всего приложения описан в [главном README](../README.md)

Логи бэкенда:

```bash
docker compose logs -f backend
```

## Локальная разработка

Нужны Java 21 и Maven
Из корня проекта:

```bash
docker compose stop frontend backend
docker compose up -d db
cd backend
mvn spring-boot:run
```

При стандартных настройках БД приложение подключится автоматически
Если менял настройки, задай `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` и `DB_PASSWORD`
в окружении запуска
Maven не читает `.env` автоматически

## Тесты и форматирование

Из папки `backend`
Для тестов нужна запущенная БД

```bash
mvn test
mvn spotless:check checkstyle:check
```

Применить форматирование:

```bash
mvn spotless:apply
```

[Описание API](../docs/openapi.yaml)
