# Fraud Detection System - Complete Setup Guide

This is a full-stack fraud detection system with:
- **Backend**: Spring Boot REST API (Java)
- **Frontend**: React Single Page Application
- **Original Core**: Java fraud detection engine

## Quick Start

### Run without Maven (JDK only)

If you do not have Maven installed, use the standalone API (same endpoints as Spring Boot):

```bat
cd standalone-server
run-api.bat
```

Or manually: `javac -encoding UTF-8 -d out` on all `src/**/*.java`, then `java -cp out com.frauddetection.standalone.StandaloneServer`.

Then start the React app in another terminal: `cd fraud-detection-ui` → `npm install` → `npm run dev`.

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- Maven 3.8+
- Git

### Project Structure

```
java_project/
├── fraud-detection-api/          # Spring Boot REST API
│   ├── src/main/java/com/frauddetection/
│   │   ├── model/               # Domain models (Transaction, UserProfile, FraudAlert)
│   │   ├── service/             # Business logic (FraudDetectionService, UserService)
│   │   ├── controller/          # REST endpoints
│   │   ├── dto/                 # Data transfer objects
│   │   └── FraudDetectionApplication.java  # Main entry point
│   ├── pom.xml
│   └── README.md
│
├── fraud-detection-ui/           # React Frontend
│   ├── src/
│   │   ├── components/          # React components
│   │   ├── api/                 # API client
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   ├── vite.config.js
│   └── README.md
│
├── Original source files (no longer needed):
│   ├── AlertSystem.java
│   ├── FraudAlert.java
│   ├── FraudDetectionEngine.java
│   ├── Main.java
│   ├── Transaction.java
│   └── UserProfile.java
└── README.md (this file)
```

## Installation & Running

### Step 1: Start the Backend (Spring Boot API)

```bash
cd fraud-detection-api
mvn clean install
mvn spring-boot:run
```

The API will start on `http://localhost:8080/api`

What's running:
- ✅ User profile management
- ✅ Transaction analysis engine
- ✅ Fraud alert system
- ✅ Risk scoring (0-100)

Endpoints available:
- `POST /api/users` - Create user
- `GET /api/users/{userId}` - Get user
- `POST /api/transactions/analyze` - Analyze transaction
- `GET /api/alerts` - View all alerts
- `PUT /api/alerts/{alertId}/status` - Update alert status

### Step 2: Start the Frontend (React App)

In a new terminal:

```bash
cd fraud-detection-ui
npm install
npm run dev
```

The UI will start on `http://localhost:5173`

## Using the System

### 1. Create a User Profile
- Fill in the user details (name, location, spending patterns)
- Click "Create Profile"

### 2. Submit Transactions
- Select merchant category (RESTAURANT, ELECTRONICS, GAMBLING, CRYPTO, etc.)
- Enter amount, location, and country
- Click "Submit Transaction"
- The system will analyze in real-time

### 3. View Fraud Alerts
- Alerts appear on the right side panel
- Severity levels: LOW 🔵 MEDIUM 🟡 HIGH 🟠 CRITICAL 🔴
- Risk scores show fraud probability (0-100)
- See detailed reasons for each alert

### 4. Update Alert Status
- Mark alerts as: PENDING, REVIEWED, CONFIRMED_FRAUD, FALSE_POSITIVE

## Fraud Detection Factors

The system analyzes:

1. **Spending Pattern Analysis** (30%)
   - Amount spikes beyond user average
   - Exceeds historical maximum
   - Suspiciously round amounts

2. **Location Anomalies** (25%)
   - Transactions from new countries/cities
   - High-risk country detection
   - Impossible travel detection

3. **Velocity Checks** (20%)
   - Multiple transactions in short time window
   - Rapid-fire attack detection

4. **Time Anomalies** (10%)
   - Unusual transaction hours (22:00-04:00)

5. **Merchant Risk** (15%)
   - High-risk categories: GAMBLING, CRYPTO, JEWELRY, FOREX, WIRE_TRANSFER
   - Category-based scoring

## API Examples

### Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USR-123456",
    "name": "Rahul Sharma",
    "homeCountry": "India",
    "homeCity": "Bhopal",
    "averageMonthlySpend": 45000,
    "maxSingleTransaction": 12000
  }'
```

### Analyze Transaction
```bash
curl -X POST http://localhost:8080/api/transactions/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USR-123456",
    "amount": 150000,
    "merchantCategory": "CRYPTO",
    "location": "Mumbai",
    "country": "India",
    "transactionType": "WIRE_TRANSFER"
  }'
```

Response for high-risk transaction:
```json
{
  "transactionId": "TXN-987654321",
  "status": "BLOCKED",
  "message": "❌ CRITICAL FRAUD ALERT - TRANSACTION BLOCKED",
  "riskScore": 87.5,
  "alert": {
    "alertId": "ALT-69250",
    "severity": "CRITICAL",
    "blocked": true,
    "amount": "₹150000.00",
    "location": "Mumbai, India",
    "merchantCategory": "CRYPTO",
    "reasons": [
      "Amount ₹150000 is 3.0x above recent average (₹50000)",
      "Suspiciously round transaction amount: ₹150000",
      "High-risk merchant category: CRYPTO"
    ]
  }
}
```

## Troubleshooting

### API not responding
- Check if backend is running: `http://localhost:8080/api/users`
- Check Maven build: `mvn clean install`
- Check Java version: `java -version` (should be 17+)

### Frontend can't connect to API
- Ensure backend is running on `http://localhost:8080/api`
- Check CORS is configured (it is in FraudDetectionApplication.java)
- Check browser console for errors

### Transaction analysis is slow
- First call may take longer due to JVM startup
- Subsequent calls should be immediate

## Development

### Backend Technologies
- Spring Boot 3.2.0
- Java 17
- Maven
- Lombok (reducing boilerplate)

### Frontend Technologies
- React 18
- Vite (fast build tool)
- Axios (HTTP client)
- CSS3 Grid & Flexbox

### Adding New Features
- Add REST endpoints in `controller/`
- Add business logic in `service/`
- Add UI components in `src/components/`
- Update API client in `src/api/fraudDetectionAPI.js`

## Production Deployment

### Backend
```bash
mvn clean package
java -jar fraud-detection-api/target/fraud-detection-api-2.0.jar
```

### Frontend
```bash
npm run build
# Deploy 'dist' directory to any static hosting (Vercel, Netlify, etc.)
```

## Security Notes

This is a demo system. For production:
- Add authentication (JWT tokens)
- Add database persistence (SQL)
- Implement rate limiting
- Add input validation & sanitization
- Use HTTPS
- Add comprehensive logging
- Implement audit trails

## License

MIT

## Support

For issues or questions, check the individual README files:
- [Backend README](fraud-detection-api/README.md)
- [Frontend README](fraud-detection-ui/README.md)
