# E-Ticket System - Setup Guide

## Prerequisites

- Java 21
- Docker + Docker Compose
- Maven 3.9+
- Git (optional, for version control)

## Start the stack

```bash
docker compose up -d
docker compose ps
```

Services:

- PostgreSQL: localhost:5433
- Redis: localhost:6379
- Kafka: localhost:9093 (host listener)
- pgAdmin: http://localhost:5050
- Kafka UI: http://localhost:8081

## Build and run the app

```bash
./mvnw clean install
./mvnw spring-boot:run
```

App base URL:

- http://localhost:8083/api

Swagger UI:

- http://localhost:8083/api/swagger-ui/index.html

## Database access (Docker)

```bash
docker exec -it e-ticket-postgres psql -U e_ticket_user -d e_ticket_db
\dt
\q
```

pgAdmin settings:

- Host: postgres
- Port: 5432
- User: e_ticket_user
- Password: e_ticket_pass

## Kafka quick test

```bash
docker exec -it e-ticket-kafka bash
kafka-topics --list --bootstrap-server localhost:9092
```

## Redis quick test

```bash
docker exec -it e-ticket-redis redis-cli
PING
```

### 4️⃣ Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'

# Response includes JWT token
# Use token in subsequent requests:
# Authorization: Bearer <token>
```

---

## 🐛 Troubleshooting

### Issue: Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>

# Or change port in application.yaml:
server:
  port: 8081
```

### Issue: PostgreSQL Connection Failed

```bash
# Check container status
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres

# Wait 10 seconds and try again
```

### Issue: Kafka Not Starting

```bash
# Check Kafka logs
docker-compose logs kafka

# Check Zookeeper
docker-compose logs zookeeper

# Both should be healthy
docker-compose ps
```

### Issue: Maven Build Fails

```bash
# Clear Maven cache
mvn clean

# Remove target directory
rm -rf target

# Try building again
mvn install -DskipTests

# If still fails, check Java version
java -version  # Should be 21+
```

### Issue: Application Won't Start

```bash
# Check application logs
mvn spring-boot:run

# Look for error messages
# Common issues:
# - Port 8080 in use
# - Database not accessible
# - Kafka not running

# Verify all services
docker-compose ps
```

### Issue: Kafka Messages Not Being Consumed

```bash
# Check if topics exist
docker exec e-ticket-kafka kafka-topics \
  --list --bootstrap-server localhost:9092

# Check consumer groups
docker exec e-ticket-kafka kafka-consumer-groups \
  --bootstrap-server localhost:9092 \
  --list

# Check consumer group details
docker exec e-ticket-kafka kafka-consumer-groups \
  --bootstrap-server localhost:9092 \
  --group e-ticket-group \
  --describe
```

---

## 🔄 Common Commands

### Docker Management

```bash
# View all running containers
docker-compose ps

# View logs
docker-compose logs -f <service-name>  # postgres, redis, kafka, etc.

# Stop all services
docker-compose stop

# Restart all services
docker-compose restart

# Remove all containers (keeps volumes)
docker-compose down

# Remove everything including volumes
docker-compose down -v

# Rebuild containers
docker-compose up -d --build
```

### Maven Commands

```bash
# Build without tests
mvn clean install -DskipTests

# Run tests
mvn test

# Run specific test
mvn test -Dtest=MovieServiceTest

# Check dependencies
mvn dependency:tree

# Update snapshots
mvn clean install -U
```

### Application Logs

```bash
# View logs file
cat logs/e-ticket.log

# Follow logs in real-time (Linux/Mac)
tail -f logs/e-ticket.log

# Follow logs in real-time (Windows PowerShell)
Get-Content logs/e-ticket.log -Wait
```

---

## ✅ Verification Checklist

After setup, verify:

- [ ] `docker-compose ps` shows all services as "Up"
- [ ] pgAdmin accessible at http://localhost:5050
- [ ] Kafka UI accessible at http://localhost:8081
- [ ] `mvn clean install` builds successfully
- [ ] `mvn spring-boot:run` starts without errors
- [ ] http://localhost:8080/api/actuator/health returns {"status":"UP"}
- [ ] http://localhost:8080/api/swagger-ui.html shows API docs
- [ ] PostgreSQL tables created (check pgAdmin)
- [ ] Redis responding (`docker exec e-ticket-redis redis-cli ping`)
- [ ] Kafka topics created (check Kafka UI)

---

## 🆘 Getting Help

1. **Check logs:** `docker-compose logs -f <service>`
2. **Restart services:** `docker-compose restart`
3. **Check documentation:** See DEVELOPMENT_GUIDE.md
4. **Search online:** Spring Boot, Kafka, PostgreSQL docs

---

**Last Updated:** May 2026  
**Version:** 1.0
