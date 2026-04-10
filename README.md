# Sells CRM (Sells CReaM)

Упрощенная CRM-система для управления информацией о продавцах и их транзакциях.

### Стэк

- OpenJDK 25 (eclipse-temurin jre 25) 
- Spring Boot v4.0.5
- Gradle v9.4.1
- PostgreSQL
- Docker + Docker Compose

## Конфигурация

Данные для подключения к БД указаны в .env файле.

Можно использовать пример переименовав (скопировав) `.env.example` -> `.env`

```shell
cp .env.example .env
```

## Сборка

Нет необходимости в локальной установке JDK или gradle. Только Docker + Docker Compose

```shell
./gradlew build       # Сборка Spring проекта
docker compose build  # Сборка образов
# Или для запуска: docker compose up --build
```

При сборке перед первым запуском может понадобиться сборка без тестов (т.к. таблицы для бд создаются автоматически пр запуске `spring.jpa.hibernate.ddl-auto=update`)

```shell
./gradlew build -x test
```

### Запуск 

Указать данные для подключения к бд (см. Конфигурация) и запустить:

```shell
docker compose up
# Или со сборкой образов: docker compose up --build
```

API будет доступно по адресу [localhost:8080](http://localhost:8080)

## Примеры использования API

### Продавцы (Sellers)

#### Получить всех продавцов
```bash
curl -X GET "http://localhost:8080/seller/?page=0&size=10"
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "John Doe",
    "contactInfo": "john@example.com",
    "registrationDate": "2024-01-15T10:30:00"
  }
]
```

#### Получить продавца по ID
```bash
curl -X GET "http://localhost:8080/seller/1"
```

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "contactInfo": "john@example.com",
  "registrationDate": "2024-01-15T10:30:00"
}
```

#### Создать нового продавца
```bash
curl -X POST "http://localhost:8080/seller" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Nikita Popov",
    "contactInfo": "nikitap@example.com",
    "registrationDate": "2024-04-10T23:00:00"
  }'
```

**Response:**
```json
{
  "id": 2,
  "name": "Ivan Petrov",
  "contactInfo": "ivan@example.com",
  "registrationDate": "2024-04-10T23:00:00"
}
```

#### Обновить продавца
```bash
curl -X PUT "http://localhost:8080/seller/1" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Will Smith",
    "contactInfo": "will.smith@example.com",
    "registrationDate": "2024-01-15T10:30:00"
  }'
```

#### Удалить (деактивировать) продавца
```bash
curl -X DELETE "http://localhost:8080/seller/1"
```

**Response:** `204 No Content`

#### Получить продавцов с суммой продаж ниже указанной
```bash
curl -X GET "http://localhost:8080/seller/below-sum" \
  -H "Content-Type: application/json" \
  -d '{
    "minSum": 10000,
    "startDate": "2024-01-01T00:00:00",
    "endDate": "2024-12-31T23:59:59"
  }'
```

**Response:**
```json
[
  {
    "sellerId": 1,
    "sellerName": "John Doe",
    "totalRevenue": 8500,
    "transactionCount": 5
  }
]
```

#### Получить лучший период для продавца
```bash
curl -X GET "http://localhost:8080/seller/1/best-period" \
  -H "Content-Type: application/json" \
  -d '{
    "periodDays": 30
  }'
```

**Response:**
```json
{
  "sellerId": 1,
  "sellerName": "John Doe",
  "startDate": "2024-03-01T00:00:00",
  "endDate": "2024-03-31T23:59:59",
  "transactionCount": 15,
  "periodDays": 30
}
```

#### Получить лучшего продавца
```bash
curl -X POST "http://localhost:8080/seller/best" \
  -H "Content-Type: application/json" \
  -d '{
    "period": "MONTH",
    "startDateTime": "2024-01-01T00:00:00"
  }'
```

Допустимые значения для `period`: `DAY`, `MONTH`, `QUARTER`, `YEAR`

**Response:**
```json
{
  "sellerId": 1,
  "sellerName": "John Doe",
  "period": "MONTH",
  "startDate": "2024-01-01T00:00:00",
  "endDate": "2024-01-31T23:59:59",
  "totalRevenue": 50000,
  "transactionCount": 25
}
```

---

### Транзакции (Transactions)

#### Получить все транзакции
```bash
curl -X GET "http://localhost:8080/transaction/?page=0&size=10"
```

**Response:**
```json
[
  {
    "id": 1,
    "sellerId": 1,
    "amount": 5000,
    "paymentType": "CARD",
    "transactionDate": "2024-04-10T14:30:00"
  }
]
```

Допустимые значения для `paymentType`: `CASH`, `CARD`, `TRANSFER`

#### Получить транзакцию по ID
```bash
curl -X GET "http://localhost:8080/transaction/1"
```

#### Создать новую транзакцию
```bash
curl -X POST "http://localhost:8080/transaction" \
  -H "Content-Type: application/json" \
  -d '{
    "sellerId": 1,
    "amount": 7500,
    "paymentType": "CARD",
    "transactionDate": "2024-04-10T23:00:00"
  }'
```

**Response:**
```json
{
  "id": 2,
  "sellerId": 1,
  "amount": 7500,
  "paymentType": "CARD",
  "transactionDate": "2024-04-10T23:00:00"
}
```

#### Удалить транзакцию
```bash
curl -X DELETE "http://localhost:8080/transaction/1"
```

**Response:** `204 No Content`

#### Получить все транзакции продавца
```bash
curl -X GET "http://localhost:8080/transaction/seller/1"
```

**Response:**
```json
[
  {
    "id": 1,
    "sellerId": 1,
    "amount": 5000,
    "paymentType": "CARD",
    "transactionDate": "2024-04-10T14:30:00"
  },
  {
    "id": 2,
    "sellerId": 1,
    "amount": 7500,
    "paymentType": "TRANSFER",
    "transactionDate": "2024-04-11T10:15:00"
  }
]
```
