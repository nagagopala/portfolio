# 🏦 Banking Transaction API

A production-grade **Core Banking REST API** built with **Java 17 + Spring Boot 3**.
Demonstrates real-world banking backend development with security, caching, and containerization.

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT |
| Database | MySQL 8 |
| Cache | Redis |
| ORM | Spring Data JPA / Hibernate |
| Docs | Swagger / OpenAPI 3 |
| Build | Maven |
| Container | Docker + Docker Compose |

---

## 🚀 Features

- ✅ User Registration & Login with JWT Authentication
- ✅ Create Bank Accounts (Savings / Current)
- ✅ Deposit, Withdraw, Transfer Money
- ✅ Paginated Transaction History
- ✅ Redis Caching for Account Balance
- ✅ Global Exception Handling
- ✅ Input Validation
- ✅ Swagger UI Documentation
- ✅ Docker + Docker Compose Setup
- ✅ Unit & Integration Tests

---

## 🏗️ Architecture

```
banking-api/
├── controller/       # REST API endpoints
├── service/          # Business logic interfaces
├── serviceimpl/      # Business logic implementations
├── repository/       # JPA data access layer
├── entity/           # Database models
├── dto/
│   ├── request/      # API input objects
│   └── response/     # API output objects
├── config/           # Security, Redis, Swagger config
├── security/         # JWT filter, UserDetailsService
├── exception/        # Global exception handling
└── util/             # JWT helper, Account generator
```

---

## ⚡ Quick Start

### Option 1 — Docker (Recommended)
```bash
git clone https://github.com/YOUR_USERNAME/banking-api.git
cd banking-api
docker-compose up --build
```
App runs at: http://localhost:8080

### Option 2 — Local Setup
Prerequisites: Java 17, Maven, MySQL, Redis

```bash
# 1. Clone the repo
git clone https://github.com/YOUR_USERNAME/banking-api.git
cd banking-api

# 2. Update DB credentials in:
# src/main/resources/application.properties

# 3. Run the app
mvn spring-boot:run
```

---

## 📖 API Documentation

Swagger UI: http://localhost:8080/swagger-ui.html

### Key Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/auth/register | Register new user |
| POST | /api/auth/login | Login & get JWT |
| POST | /api/accounts | Create bank account |
| GET | /api/accounts | Get my accounts |
| GET | /api/accounts/{accountNumber} | Get account details |
| POST | /api/transactions/{accountNumber}/deposit | Deposit money |
| POST | /api/transactions/{accountNumber}/withdraw | Withdraw money |
| POST | /api/transactions/{accountNumber}/transfer | Transfer money |
| GET | /api/transactions/{accountNumber}/history | Transaction history |

---

## 🧪 Run Tests

```bash
mvn test
```

---

## 👨‍💻 Author

**Naga Gopala Krishna Nakkala**
Senior Java & Spring Boot Developer | Banking Domain
- 4.5+ years building fintech and banking systems
- Expert in Microservices, Kafka, Redis, Docker, Kubernetes
