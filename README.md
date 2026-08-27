# Employee Management Service

Spring Boot REST API for employee management with JWT authentication and reporting.

## Tech stack

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- MySQL
- Maven Wrapper

## Prerequisites

- JDK 17+
- MySQL 8+
- Git

## Setup

Create the database:

```sql
CREATE DATABASE employee_management;
```

Set environment variables before running the app:

```bash
export DB_URL=jdbc:mysql://localhost:3306/employee_management
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret
```

## Run

```bash
./mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

## Auth endpoints

### Register

```http
POST /auth/register
Content-Type: application/json
```

```json
{
  "username": "alice",
  "password": "password123",
  "role": "USER"
}
```

### Login

```http
POST /auth/login
Content-Type: application/json
```

```json
{
  "username": "alice",
  "password": "password123"
}
```

### Refresh token

```http
POST /auth/refresh
```

Requires the refresh token cookie returned by the login response.

## Employee endpoints

All employee APIs require a valid JWT in the `Authorization` header.

```http
Authorization: Bearer YOUR_ACCESS_TOKEN
```

### List employees

```http
GET /api/employees?page=0&size=10
```

### Search employees

```http
GET /api/employees?name=alice&department=Engineering
```

### Get employee by ID

```http
GET /api/employees/{id}
```

### Create employee

```http
POST /api/employees
```

### Update employee

```http
PUT /api/employees/{id}
```

### Delete employee

```http
DELETE /api/employees/{id}
```

### Employee summary report

```http
GET /api/employees/report/summary?from=2026-01-01&to=2026-12-31&department=all
```

## Build and test

```bash
./mvnw test
./mvnw clean package
```

## Notes

- The app uses JWT access tokens and refresh-token cookies.
- Admin access is required for create, update, and delete employee actions.
- Local machine-specific settings should stay out of Git commits.
