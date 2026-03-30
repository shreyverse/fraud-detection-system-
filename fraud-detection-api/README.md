# Fraud Detection API

REST API for the Advanced Fraud Detection System built with Spring Boot.

## Build & Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Build

```bash
cd fraud-detection-api
mvn clean build
```

### Run

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api`

## API Endpoints

### Users
- `POST /api/users` - Create a new user profile
- `GET /api/users` - Get all users
- `GET /api/users/{userId}` - Get user profile
- `PUT /api/users/{userId}` - Update user profile

### Transactions
- `POST /api/transactions/analyze` - Analyze a transaction for fraud

### Alerts
- `GET /api/alerts` - Get all fraud alerts
- `GET /api/alerts/user/{userId}` - Get alerts for a specific user
- `PUT /api/alerts/{alertId}/status` - Update alert status
- `DELETE /api/alerts` - Clear all alerts

## Request Examples

### Create User
```json
POST /api/users
{
  "userId": "USR-12345",
  "name": "John Doe",
  "homeCountry": "India",
  "homeCity": "Bhopal",
  "averageMonthlySpend": 45000,
  "maxSingleTransaction": 12000
}
```

### Analyze Transaction
```json
POST /api/transactions/analyze
{
  "userId": "USR-12345",
  "amount": 8000,
  "merchantCategory": "ELECTRONICS",
  "location": "Pune",
  "country": "India",
  "transactionType": "POS"
}
```

## Features

- Real-time fraud detection
- Spending pattern analysis
- Location anomaly detection
- Velocity attack detection
- Time-based anomaly detection
- Merchant category risk assessment
- Composite risk scoring (0-100)
- Alert system with severity levels
