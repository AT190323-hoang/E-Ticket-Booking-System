# E-Ticket Booking System

Spring Boot backend for an e-ticket booking platform with authentication, role-based access, bookings, payments, reviews, and event-driven workflows.

## Features

- User registration/login with JWT-based authentication and role-based authorization.
- Movie, theater, showtime, booking, payment, and review APIs.
- Redis cache for hot read paths and Redis-backed HTTP sessions.
- Kafka events for booking/payment/review workflows.

## Tech Stack

- Java 21, Spring Boot 4.0.6, Spring Security
- PostgreSQL 15, JPA/Hibernate, Flyway
- Redis, Kafka, Docker Compose

## Quick Start

### Prerequisites

- Java 21
- Docker + Docker Compose
- Maven 3.9+

### Start dependencies

```bash
docker compose up -d
```

### Build and run

```bash
./mvnw clean install
./mvnw spring-boot:run
```

### URLs

- API base: http://localhost:8083/api/v1
- Swagger UI: http://localhost:8083/api/swagger-ui/index.html
- pgAdmin: http://localhost:5050 (admin@pgadmin.org / admin)
- Kafka UI: http://localhost:8081

## Project structure

```
src/main/java/com/ticketbooking/e_ticket/
  controller/   REST endpoints
  service/      business logic
  repository/   data access
  entity/       JPA entities
  dto/          request/response models
  config/       security + app config
  event/        Kafka events and consumers
```

## Local accounts

Seeded users (created on startup if missing):

- admin@eticket.local / Admin@123
- user@eticket.local / User@123

## Database and migrations

Flyway migrations are stored in [src/main/resources/db/migration](src/main/resources/db/migration). The app is configured to use PostgreSQL on port 5433 with UUID identifiers.

## Running tests

```bash
./mvnw test
```

### Check Test Coverage
```bash
mvn clean test jacoco:report
```

---

## 🐛 Troubleshooting

### Port already in use
```bash
# Change port in application.yaml
server:
  port: 8081
```

### PostgreSQL connection failed
```bash
# Check docker status
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### Kafka not working
```bash
# Check Kafka logs
docker-compose logs kafka

# Create test topic
docker exec kafka kafka-topics --create \
  --topic booking-events \
  --bootstrap-server localhost:9092
```

---

## 📖 Documentation

- **[SETUP.md](./SETUP.md)** - Detailed environment setup & troubleshooting
- **[DEVELOPMENT_GUIDE.md](./DEVELOPMENT_GUIDE.md)** - Step-by-step feature development
- **Swagger UI** - Auto-generated API docs at http://localhost:8080/api/swagger-ui.html

---

## 🤝 Contributing

1. Fork repository
2. Create feature branch: `git checkout -b feature/add-something`
3. Commit changes: `git commit -m "feat: add something"`
4. Push to branch: `git push origin feature/add-something`
5. Open Pull Request

---

## 📝 License

This project is for educational purposes. MIT License.

---

**Last Updated:** May 2026  
**Version:** 1.0  
**Maintained by:** Your Name
