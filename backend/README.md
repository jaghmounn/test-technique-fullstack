# 📦 Pricing Engine API

## 📌 Overview

The Pricing Engine is a Spring Boot-based backend application designed to compute dynamic quotes based on business rules such as products, zones, and pricing rules. It exposes a clean REST API and follows a layered architecture to ensure maintainability, scalability, and testability.

The project was built with a strong focus on:

- Clean API design
- Robust error handling
- Test coverage with JaCoCo
- Clear separation of concerns
- Incremental development using TODO-driven improvements

## 🏗️ Architecture & Design Choices

### 🔹 Layered Architecture

The application follows a standard layered architecture:

- **Controller Layer**: Handles HTTP requests and responses
- **Service Layer**: Business logic and pricing computation
- **Repository Layer**: Data access using Spring Data JPA
- **DTO Layer**: API request/response models
- **Entity Layer**: Database models

This separation ensures:

- Easy maintainability
- Clear responsibility boundaries
- Testable business logic

### 🔌 API Design

The API follows RESTful principles:

**Design principles applied:**
- Resource-based URLs (`/api/products`, `/api/quotes`)
- Proper HTTP methods:
  - `GET` → Retrieve data
  - `POST` → Create quotes
- Stateless communication
- Consistent JSON request/response format
- Validation at DTO level using Bean Validation

**Example endpoints:**
- `POST /api/quotes` → Generate a quote
- `GET /api/quotes` → Retrieve all quotes
- `GET /api/products` → List available products

### ⚙️ Pricing Logic

The pricing engine calculates quote prices based on:

- Product selection
- Zone-based pricing
- Business rules defined in PricingRule
- Quantity and constraints

The service layer ensures all rules are applied consistently in a single orchestration flow.

### 🚨 Global Exception Handling

A centralized exception handling strategy is implemented using:

- `@ControllerAdvice`

**Benefits:**
- Unified error response format
- Cleaner controller code (no try/catch blocks)
- Easier debugging and logging

**Standard error response format:**
```json
{
  "timestamp": "2026-04-11T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid productId",
  "path": "/api/quotes"
}
```

**Custom exceptions are used for:**
- `ResourceNotFoundException`
- `ValidationException`
- `BusinessRuleException`

## 🚀 How to Run the Application

### Prerequisites
- Java 17 or higher
- Maven 3.8+

### Quick Start
1. **Clone the repository:**
   ```bash
   git clone <repository-url>
   cd backend
   ```

2. **Build the application:**
   ```bash
   mvn clean install
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application:**
   - API endpoints: `http://localhost:8080/api/`
   - H2 Database Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:testdb`
     - Username: `sa`
     - Password: *(empty)*

### Testing the API
```bash
# Get all products
curl http://localhost:8080/api/products

# Create a quote
curl -X POST http://localhost:8080/api/quotes \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "zoneCode": "TUN",
    "clientName": "John Doe",
    "clientAge": 30
  }'

# Get all quotes
curl http://localhost:8080/api/quotes
```

## 🧪 Testing Strategy

### Unit & Integration Tests

The application includes comprehensive unit tests for service and controller layers, with 15 test cases covering various scenarios.

### Code Coverage with JaCoCo

We integrated JaCoCo to measure test coverage.

**Why JaCoCo?**
- Ensures code reliability
- Helps detect untested business logic
- Enforces quality gates in CI/CD pipelines

**Coverage focus:**
- Service layer logic (high priority)
- Controller endpoints
- Exception handling paths

### PricingServiceTest Details

The `PricingServiceTest` class contains 15 comprehensive test cases:

**Age Category Tests:**
- `testCalculateQuoteForAdult()` - Tests pricing for clients aged 25-45 (1.0x multiplier)
- `testCalculateQuoteForYoungClient()` - Tests pricing for clients aged 18-24 (1.3x multiplier)
- `testCalculateQuoteForSeniorClient()` - Tests pricing for clients aged 46-65 (1.2x multiplier)
- `testCalculateQuoteForElderlyClient()` - Tests pricing for clients aged 66-99 (1.5x multiplier)

**Age Boundary Tests:**
- `testAgeBoundariesYoungToAdult()` - Verifies age 24 (young) vs age 25 (adult)
- `testAgeBoundariesAdultToSenior()` - Verifies age 45 (adult) vs age 46 (senior)
- `testAgeBoundariesSeniorToElderly()` - Verifies age 65 (senior) vs age 66 (elderly)

**Error Handling Tests:**
- `testCalculateQuoteWithInvalidProductId()` - Tests exception for non-existent product
- `testCalculateQuoteWithInvalidZoneCode()` - Tests exception for invalid zone code

**Data Retrieval Tests:**
- `testGetQuoteById()` - Tests quote retrieval by ID
- `testGetAllQuotes()` - Tests retrieval of all quotes
- `testGetQuotesByProductId_valid()` - Tests filtering quotes by product ID
- `testGetQuotesByProductId_invalid()` - Tests filtering with non-existent product ID

**Price Filtering Tests:**
- `testGetQuotesAbovePrice_hasMatches()` - Tests filtering quotes above a price threshold
- `testGetQuotesAbovePrice_noMatches()` - Tests filtering when no quotes match the threshold

**Test Execution:**
```bash
# Run all tests
mvn test

# Generate coverage report
mvn jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

All tests use the H2 in-memory database with data loaded from `data.sql`, ensuring consistent test environments.