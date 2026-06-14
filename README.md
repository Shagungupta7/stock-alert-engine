# Stock Alert Engine

A microservices-based stock price alert system built with Java Spring Boot, Kafka, Redis, and PostgreSQL.

## Architecture

```
User Service (8081) ──────────────────────────────────────┐
                                                           │ JWT (shared secret)
Alert Service (8082) ──── Kafka (alert-triggered) ────► Notification Service (8083)
     │                                                         │
     ▼                                                         ▼
PostgreSQL (alertdb)                                      Mailtrap SMTP
PostgreSQL (userdb)
Redis (token blacklist)
```

## Services

| Service              | Port | Responsibility                                  |
|----------------------|------|-------------------------------------------------|
| user-service         | 8081 | Register, login, JWT issue & refresh            |
| alert-service        | 8082 | CRUD alerts, scheduled price check, Kafka pub   |
| notification-service | 8083 | Kafka consumer, sends email on alert trigger    |

## Prerequisites

- Docker + Docker Compose
- Java 17+ and Maven (for local development)
- A [Mailtrap](https://mailtrap.io) account (free) for email testing

---

## Running with Docker Compose

### 1. Clone the repo

```bash
git clone https://github.com/Shagungupta7/stock-alert-engine.git
cd stock-alert-engine
```

### 2. Set your email credentials

Create a `.env` file in the root:

```env
MAIL_USERNAME=your-mailtrap-username
MAIL_PASSWORD=your-mailtrap-password
```

> Get your credentials from Mailtrap → Email Testing → Inboxes → SMTP Settings.

### 3. Start everything

```bash
docker-compose up --build
```

This starts: Postgres, Redis, Zookeeper, Kafka, and all 3 services.

---

## API Reference

### User Service — `http://localhost:8081`

#### Register
```
POST /api/auth/register
{
  "name": "Shagun Gupta",
  "email": "shagun@example.com",
  "password": "secret123"
}
```

#### Login
```
POST /api/auth/login
{
  "email": "shagun@example.com",
  "password": "secret123"
}
```
Returns `accessToken` and `refreshToken`.

#### Refresh Token
```
POST /api/auth/refresh
{
  "refreshToken": "<your-refresh-token>"
}
```

#### Logout
```
POST /api/auth/logout
Authorization: Bearer <access-token>
```

#### Get Profile
```
GET /api/auth/profile
Authorization: Bearer <access-token>
```

---

### Alert Service — `http://localhost:8082`

All endpoints require `Authorization: Bearer <access-token>`.

#### Create Alert
```
POST /api/alerts
{
  "stockSymbol": "AAPL",
  "alertType": "PRICE_ABOVE",
  "targetPrice": 190.00
}
```
`alertType` is either `PRICE_ABOVE` or `PRICE_BELOW`.

#### List My Alerts
```
GET /api/alerts
```

#### Get Single Alert
```
GET /api/alerts/{id}
```

#### Cancel Alert
```
DELETE /api/alerts/{id}
```

---

## How It Works

1. User registers and logs in via **User Service** → gets a JWT.
2. User creates a stock alert via **Alert Service** (e.g. "notify me when AAPL > $190").
3. **Alert Service** runs a scheduler every 30 seconds, fetches simulated prices for all active alert symbols, and checks conditions.
4. When a condition is met, the alert is marked `TRIGGERED` and an event is published to the Kafka topic `alert-triggered`.
5. **Notification Service** consumes the event and sends an email to the user's Mailtrap inbox.

---

## Project Structure

```
stock-alert-engine/
├── docker-compose.yml
├── init.sql
├── .env                          ← create this locally, do not commit
├── user-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/stockalert/userservice/
│       ├── controller/AuthController.java
│       ├── service/UserService.java
│       ├── security/
│       │   ├── JwtUtil.java
│       │   ├── JwtAuthenticationFilter.java
│       │   └── CustomUserDetailsService.java
│       ├── config/
│       │   ├── SecurityConfig.java
│       │   └── RedisConfig.java
│       ├── model/User.java
│       ├── dto/UserDto.java
│       └── repository/UserRepository.java
├── alert-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/stockalert/alertservice/
│       ├── controller/
│       │   ├── AlertController.java
│       │   └── GlobalExceptionHandler.java
│       ├── service/
│       │   ├── AlertService.java
│       │   └── StockPriceService.java
│       ├── kafka/AlertEventProducer.java
│       ├── security/
│       │   ├── JwtUtil.java
│       │   ├── JwtAuthenticationFilter.java
│       │   └── AuthenticatedUser.java
│       ├── config/
│       │   ├── SecurityConfig.java
│       │   └── KafkaProducerConfig.java
│       ├── model/Alert.java
│       ├── dto/AlertDto.java
│       └── repository/AlertRepository.java
└── notification-service/
    ├── Dockerfile
    ├── pom.xml
    └── src/main/java/com/stockalert/notificationservice/
        ├── consumer/AlertEventConsumer.java
        ├── service/EmailNotificationService.java
        └── dto/AlertTriggeredEvent.java
```

---

## Tech Stack

| Layer        | Technology                        |
|--------------|-----------------------------------|
| Language     | Java 17                           |
| Framework    | Spring Boot 3.2                   |
| Auth         | Spring Security + JWT (JJWT)      |
| Messaging    | Apache Kafka                      |
| Cache/Store  | Redis (token blacklist)           |
| Database     | PostgreSQL                        |
| Email        | Spring Mail (Mailtrap SMTP)       |
| Build        | Maven                             |
| Container    | Docker + Docker Compose           |

---

## Replacing the Simulated Stock Price

`StockPriceService.java` currently returns randomised prices for demo purposes. To use a real API, replace the `fetchPrice` method with an HTTP call to a provider like:

- [Alpha Vantage](https://www.alphavantage.co/) (free tier available)
- [Finnhub](https://finnhub.io/) (free tier available)
- [Yahoo Finance (unofficial)](https://github.com/nicholasgasior/yahoo-finance)

---

## Notes

- Do not commit your `.env` file — add it to `.gitignore`
- The `.env` file must be in the same directory as `docker-compose.yml`
- Mailtrap catches all outgoing emails in a test inbox — no real emails are sent