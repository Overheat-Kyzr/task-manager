# Backend

Java 21, Spring Boot, PostgreSQL 17, jOOQ и Liquibase
Все команды выполняются из папки `backend`

## Запуск

Нужен запущенный Docker — Java и Maven установлены в контейнере

```bash
docker compose up -d
```

Команда запускает PostgreSQL и бек на `http://localhost:8080`
После готовности БД автоматически выполняются миграции, генерация jOOQ и сборка приложения
Сборка выполняется при каждом старте контейнера без запуска тестов

```bash
# Логи сборки и приложения
docker compose logs -f backend

# Пересборка после изменения кода
docker compose up -d --build

# Остановка с сохранением данных БД
docker compose down
```

## Настройки

Без `.env` используются значения по умолчанию из Compose
Для изменения настроек скопируй шаблон и отредактируй `.env`

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `APP_PORT` | `8080` | Порт бека на компьютере |
| `DB_PORT` | `5432` | Порт PostgreSQL на компьютере |
| `DB_NAME` | `task_manager` | Название базы |
| `DB_USERNAME` | `task_manager` | Пользователь БД |
| `DB_PASSWORD` | `task_manager` | Пароль БД для локальной разработки |

В контейнере бек подключается к `db:5432`
Данные БД хранятся в volume `postgres_data` — изменение `.env` не меняет учётные данные уже созданной БД

## Разработка без Docker для бека

Нужны Java 21 и Maven
Задай в окружении терминала или конфигурации запуска IDEA переменные `DB_HOST`, `DB_PORT`,
`DB_NAME`, `DB_USERNAME` и `DB_PASSWORD` по шаблону `.env.example`, где `DB_HOST=localhost`
Maven не читает `.env` автоматически
Если бек работает в Docker, сначала останови его командой `docker compose stop backend`

```bash
docker compose up -d db
mvn spring-boot:run
```

При работающей PostgreSQL и заданных переменных окружения тесты запускаются командой `mvn test`

## Форматирование

Нужны Java 21 и Maven

```bash
# Применить форматирование
mvn spotless:apply

# Проверить форматирование и наличие фигурных скобок у if/else
mvn spotless:check checkstyle:check
```

Контракт API и форматы запросов — в [OpenAPI](../docs/openapi.yaml)
