# ReconcileX - Fintech Backend Platform

ReconcileX is a production-grade backend platform simulating a real-world fintech banking system. It handles payments, multi-system financial consistency, reconciliation against external banking systems, and automated ERP ledger accounting.

## Architecture & Tech Stack
The platform uses a microservices, event-driven architecture with Kafka.

- **Infrastructure:** `docker-compose` (PostgreSQL, Kafka, Zookeeper, LocalStack simulating AWS S3 & SQS).
- **Payment Service:** Java Spring Boot 3 + PostgreSQL. Handles deposits, transfers, idempotency.
- **Reconciliation Engine:** Python + FastAPI. Matches internal transactions with external records.
- **ERP Ledger Service:** Node.js + Sequelize. Double-entry accounting system tracking debits/credits.
- **Reporting Service:** Node.js + Express. Generates financial summaries and CSV exports.
- **Notification Service:** Java Spring Boot. Listens to events (e.g. failed payments, finished reconciliations) and mocks notifications.
- **API Gateway:** Node.js + Express. Centralized routing, rate limiting, and mock JWT auth.

## Prerequisites
- Docker & docker-compose
- Java 17
- Python 3.10+
- Node.js 18+
- Maven

## How to Run

### 1. Start Infrastructure
```bash
docker-compose up -d
```
This spins up PostgreSQL, Kafka, Zookeeper, and LocalStack. It also initializes an S3 bucket and SQS queue.

### 2. Run Services
You can run each service in a separate terminal:

**Payment Service (Java):**
```bash
cd payment-service
./mvnw spring-boot:run
# Runs on port 8081
```

**Reconciliation Engine (Python):**
```bash
cd reconciliation-service
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8082
# Runs on port 8082
```

**ERP Ledger Service (Node.js):**
```bash
cd erp-ledger-service
npm install
npm start
# Runs on port 8083
```

**Reporting Service (Node.js):**
```bash
cd reporting-service
npm install
npm start
# Runs on port 8084
```

**Notification Service (Java):**
```bash
cd notification-service
./mvnw spring-boot:run
# Runs on port 8085
```

**API Gateway (Node.js):**
```bash
cd api-gateway
npm install
npm start
# Runs on port 8080
```

### 3. API Examples

**Create a Payment (via Gateway):**
```bash
curl -X POST http://localhost:8080/api/payments \
-H "Content-Type: application/json" \
-d '{
  "idempotencyKey": "uuid-1234",
  "userId": "user-999",
  "targetBankAccountId": "iban-abc",
  "amount": 150.00,
  "currency": "EUR"
}'
```

**Start Reconciliation Job:**
```bash
curl -X POST http://localhost:8080/api/reconciliation/start \
-H "Content-Type: application/json" \
-d '{
  "date": "2023-10-25"
}'
```

**Download Reconciliation Report CSV:**
```bash
curl http://localhost:8084/api/reports/csv -O
```

## Highlights
- **Event-Driven:** Payments automatically trigger ledger updates via Kafka (`PAYMENT_COMPLETED`).
- **Resiliency:** Idempotency keys prevent duplicate payments.
- **Cloud Native Simulation:** Uses LocalStack to test AWS-dependent workflows without cloud costs.
