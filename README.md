# Employee Management Service

Spring Boot REST API for employee management, JWT authentication, search, pagination, and payroll reporting.

## Technology Stack

- Java 17
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA
- Spring Security
- MySQL
- JJWT 0.12.6
- Maven Wrapper

## Project Structure

```text
src/main/java/com/example/employeemanagementservice
├── auth
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
├── employee
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
├── common/response
├── config
├── exception
└── security
```

## Prerequisites

- JDK 17 or newer
- MySQL 8 or compatible MySQL server
- macOS/Linux: use `./mvnw`
- Windows: use `mvnw.cmd`

## Database Setup

Create the database before starting the application:

```sql
CREATE DATABASE employee_management;
```

The application reads these values from environment variables. Configure them in your local VS Code run configuration or shell:

```properties
DB_URL=jdbc:mysql://localhost:3306/employee_management
DB_USERNAME=YOUR_MYSQL_USERNAME
DB_PASSWORD=YOUR_MYSQL_PASSWORD
JWT_SECRET=YOUR_JWT_SECRET

spring.jpa.hibernate.ddl-auto=update
```

The application creates or updates the `users` and `employees` tables through Hibernate. The local `.vscode/launch.json` file is ignored by Git and can contain machine-specific values.

For a shared or production environment, move the database credentials and JWT secret to environment variables or an external configuration source. Do not commit real credentials.

## Run the API

From the backend project directory:

```bash
./mvnw spring-boot:run
```

The API starts at:

```text
http://localhost:8080
```

## Build and Test

Run the test suite:

```bash
./mvnw test
```

Clean generated files and test:

```bash
./mvnw clean test
```

Build the executable JAR:

```bash
./mvnw clean package
```

Run the packaged application:

```bash
java -jar target/employeemanagementservice-0.0.1-SNAPSHOT.jar
```

## Authentication

Authentication uses a short-lived JWT access token and an HTTP-only refresh-token cookie.

1. Register or log in.
2. Copy the access token from the response body.
3. Send it in the `Authorization` header for protected endpoints.
4. When the access token expires, call `/auth/refresh`; the browser sends the HTTP-only cookie automatically.

```http
Authorization: Bearer YOUR_ACCESS_TOKEN
```

Access tokens currently expire after one minute. Refresh tokens expire after seven days.

## API Endpoints

### Authentication

#### Register

```http
POST /auth/register
Content-Type: application/json
```

Request body:

```json
{
  "username": "alice",
  "password": "YOUR_PASSWORD",
  "role": "USER"
}
```

Allowed roles are `USER` and `ADMIN`. If `role` is omitted or blank, the role defaults to `USER`.

Response:

```text
200 OK
User registered successfully
```

#### Login

```http
POST /auth/login
Content-Type: application/json
```

Request body:

```json
{
  "username": "alice",
  "password": "YOUR_PASSWORD"
}
```

Response:

```text
200 OK
YOUR_ACCESS_TOKEN
```

The response also sets an HTTP-only `refresh_token` cookie.

#### Refresh access token

```http
POST /auth/refresh
```

The request must include the `refresh_token` cookie. The endpoint returns a new access token as plain text and rotates the refresh-token cookie.

Response:

```text
200 OK
YOUR_NEW_ACCESS_TOKEN
```

### Employees

All employee endpoints require a valid access token. Creating, updating, and deleting employees require the `ADMIN` role. Reading employees requires either `USER` or `ADMIN`.

#### List, search, filter, sort, and paginate employees

```http
GET /api/employees
```

Query parameters:

| Parameter | Required | Description |
|---|---:|---|
| `name` | No | Case-insensitive search across first name, last name, email, department, job title, and phone |
| `department` | No | Case-insensitive exact department filter |
| `page` | No | Zero-based page number; default is Spring Data's default |
| `size` | No | Number of records per page |
| `sort` | No | Sort field and direction, for example `employeeId,asc` |

Example:

```http
GET /api/employees?name=engineering&page=0&size=10&sort=employeeId,asc
```

Response:

```json
{
  "employees": [
    {
      "employeeId": 201,
      "firstName": "Alice",
      "lastName": "Smith",
      "email": "alice@example.com",
      "phone": "+1 555 0100",
      "department": "Engineering",
      "jobTitle": "Software Engineer",
      "salary": 85000.00,
      "hireDate": "2026-01-15",
      "message": null
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

#### Get an employee

```http
GET /api/employees/{id}
```

Example:

```http
GET /api/employees/201
```

#### Create an employee

```http
POST /api/employees
Authorization: Bearer YOUR_ACCESS_TOKEN
Content-Type: application/json
```

Request body:

```json
{
  "employeeId": 201,
  "firstName": "Alice",
  "lastName": "Smith",
  "email": "alice@example.com",
  "phone": "+1 555 0100",
  "department": "Engineering",
  "jobTitle": "Software Engineer",
  "salary": 85000.00,
  "hireDate": "2026-01-15"
}
```

Required fields are `employeeId`, `firstName`, `lastName`, `email`, `phone`, `department`, `jobTitle`, `salary`, and `hireDate`. Salary must be greater than zero and email must be valid.

Response status: `200 OK`

#### Update an employee

```http
PUT /api/employees/{id}
Authorization: Bearer YOUR_ACCESS_TOKEN
Content-Type: application/json
```

The request body uses the same fields as create. The employee ID in the URL identifies the record being updated.

Response status: `200 OK`

#### Delete an employee

```http
DELETE /api/employees/{id}
Authorization: Bearer YOUR_ACCESS_TOKEN
```

Response:

```text
200 OK
Employee deleted successfully
```

### Reports

#### Employee report summary

```http
GET /api/employees/report/summary
Authorization: Bearer YOUR_ACCESS_TOKEN
```

Required query parameters:

| Parameter | Required | Description |
|---|---:|---|
| `from` | Yes | Start hire date in `YYYY-MM-DD` format |
| `to` | Yes | End hire date in `YYYY-MM-DD` format |
| `department` | No | Department filter; defaults to `all` |

Example:

```http
GET /api/employees/report/summary?from=2026-01-01&to=2026-12-31&department=all
```

Response:

```json
{
  "employeeCount": 12,
  "totalPayroll": 845000.00,
  "byDepartment": [
    {
      "department": "Engineering",
      "employeeCount": 7,
      "totalPayroll": 520000.00
    }
  ]
}
```

The report is calculated in the database using `COUNT`, `SUM`, and `GROUP BY` in `EmployeeRepository`.

## cURL Examples

Set the access token in a shell variable:

```bash
ACCESS_TOKEN="YOUR_ACCESS_TOKEN"
```

List employees:

```bash
curl "http://localhost:8080/api/employees?page=0&size=10&sort=employeeId,asc" \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

Search employees:

```bash
curl -G "http://localhost:8080/api/employees" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  --data-urlencode "name=alice" \
  --data-urlencode "page=0" \
  --data-urlencode "size=10"
```

Get report summary:

```bash
curl -G "http://localhost:8080/api/employees/report/summary" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  --data-urlencode "from=2026-01-01" \
  --data-urlencode "to=2026-12-31" \
  --data-urlencode "department=all"
```

Delete an employee:

```bash
curl -i -X DELETE "http://localhost:8080/api/employees/201" \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

## Error Responses

Validation failures return `400 Bad Request`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "email": "Invalid email format"
  }
}
```

Duplicate employee emails return `409 Conflict`:

```json
{
  "status": 409,
  "message": "Employee with email alice@example.com already exists"
}
```

Missing employees return `404 Not Found`:

```json
{
  "status": 404,
  "message": "Employee not found with id: 201"
}
```

## API Source Locations

- Authentication controller: `src/main/java/com/example/employeemanagementservice/auth/controller/AuthController.java`
- Authentication services: `src/main/java/com/example/employeemanagementservice/auth/service/`
- Employee controller: `src/main/java/com/example/employeemanagementservice/employee/controller/EmployeeController.java`
- Employee service: `src/main/java/com/example/employeemanagementservice/employee/service/EmployeeService.java`
- Employee repository and report queries: `src/main/java/com/example/employeemanagementservice/employee/repository/EmployeeRepository.java`
- Security configuration: `src/main/java/com/example/employeemanagementservice/config/SecurityConfig.java`
