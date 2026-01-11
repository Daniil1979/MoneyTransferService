# MoneyTransferService

**MoneyTransferService** — это REST - сервис для перевода денег между банковскими картами по спецификации OpenAPI 3.0.


Интегрируется с фронтендом: https://serp-ya.github.io/card-transfer/



---

## Требования

- **JDK 21** или выше
- Maven 3.8+
- Docker 24+
- Docker Compose
- Git
- Операционная система: **Windows**

---

## Схема приложений

```

+---------------------+        HTTP (POST)        +---------------------------+
|                     |  ←----------------------→ |                           |
|  FRONTEND           |                           |  MoneyTransferService     |
|  (React, статика)   |        localhost:5500     |  (Spring Boot + REST API) |
|  https://serp-ya    |  -----------------------→ |  - /transfer              |
|  .github.io/card-   |                           |  - /confirmOperation      |
|  transfer/          |                           |                           |
|                     |                           |  Логирование:             |
|                     |                           |  → transfers.log          |
+---------------------+                           +---------------------------+
          ↑
          | (браузер)
     Пользователь
```
1. Пользователь открывает фронтенд:  
   → https://serp-ya.github.io/card-transfer/ (в браузере)
2. Фронтенд отправляет запросы на:  
   → POST http://localhost:5500/transfer  
   → POST http://localhost:5500/confirmOperation
3. Сервис обрабатывает запросы и записывает логи в файл:  
   → transfers.log
---

## Архитектура приложения

### Технологический стек

- Язык: Java 21
- Фреймворк: Spring Boot 3.4.0
- Сборка: Maven
- Контейнеризация: Docker, Docker Compose
- Тестирование: JUnit 5, Mockito
- Логирование: запись в файл transfers.log


### Структура проекта

```
MoneyTransferService/
├── src/
│   └── main/
│       ├── java/com/example/moneytransferservice/
│       │   ├── controller/     → TransferController.java
│       │   ├── service/        → TransferService.java
│       │   ├── dto/            → DTO-классы
│       │   └── config/         → WebConfig.java (CORS)
│       └── resources/
│           └── application.properties
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── transfers.log                ← лог-файл (создаётся при запуске)
```
---

## Хранение настроек

Все настройки приложения находятся в файле:
### `src/main/resources/application.properties`

Текущие настройки:
### `server.port=8080`

Порт 5500 для внешнего доступа задаётся в docker-compose.yml через маппинг:
```
ports:
  - "5500:8080"
```

## Данные о картах

- Карточные данные не хранятся в базе данных — они передаются в теле запроса и обрабатываются в памяти.
- Нет аутентификации, балансов или постоянного хранения — это упрощённая демонстрационная реализация.
- Все активные операции хранятся во временном хранилище:  
```
private final Map<String, TransferRequest> pendingOperations = new ConcurrentHashMap<>();
```
- После подтверждения или истечения срока операция удаляется из памяти.

## Логирование

Формат записи:

```
[2026-01-06 10:30:45] Operation: abc123... | From: 1234... | To: 6543... | Amount: 1000 | Fee: 10.00 | Status: COMPLETED
```

Лог включает:

- Дату и время
- ID операции
- Номер карты списания
- Номер карты зачисления
- Сумму перевода
- Комиссию (1%)
- Статус операции (INITIATED, COMPLETED)

Файл монтируется в контейнер через docker-compose.yml:
```
volumes:
  - ./transfers.log:/app/transfers.log
```
---

## Запуск

1. Клонируйте репозиторий:
```
git clone https://github.com/Daniil1979/MoneyTransferService.git
```

2. Создайте пустой лог-файл командой в PowerShell:
```
if (!(Test-Path transfers.log)) { New-Item transfers.log -ItemType File }
```
3. Запустите через Docker Compose:
```
docker-compose up --build
```
4. Сервис будет доступен по адресу:  
→ API: http://localhost:5500  
→ Лог-файл: transfers.log в корне проекта

5. Откройте фронтенд:  
https://serp-ya.github.io/card-transfer/


---

## Пример запроса

```
curl.exe -X POST http://localhost:5500/transfer -H "Content-Type: application/json" -d '{ "cardFromNumber": "1234567890123456", "cardFromValidTill": "12/28", "cardFromCVV": "123", "cardToNumber": "6543210987654321", "amount": { "value": 1000, "currency": "RUR" } }'
```
---

## Особенности

- Поддерживается только валюта RUR.
- Комиссия: 1% от суммы перевода.
- CORS настроен для https://serp-ya.github.io. (бэкенд явно разрешает запросы только с официального демо-сайта, что обеспечивает безопасность и позволяет работать в браузере)
- Нет базы данных — все операции in-memory.
- Логирование в файл transfers.log с полной информацией по каждой операции.

---

## Тестирование

Проект включает unit-тесты на ключевые сценарии работы сервиса перевода:

Покрытые сценарии
- Инициация перевода  
Проверяется, что при валидных данных создаётся операция с уникальным operationId.
- Подтверждение перевода  
Проверяется, что подтверждение с корректным кодом (0000) возвращает тот же operationId, и операция завершается успешно.

Технологии

- JUnit 5 — фреймворк для написания тестов
- Spring Boot Test — интеграция с контекстом Spring
- Тесты запускаются в памяти — без зависимости от внешних систем (баз данных, файлов, сети)