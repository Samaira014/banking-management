# Banking Management System

A Spring Boot REST API for banking operations: signup with OTP verification, JWT authentication with refresh tokens, KYC uploads, fund transfers and admin functions.

## Features

- Signup with email and phone OTP verification
- Login with JWT access token (15 min) and refresh token (7 days)
- Refresh token rotation, with tokens stored in Redis
- Logout with access token blacklisting
- Forgot password and reset password with OTP
- KYC document upload
- Fund transfers between accounts
- Admin endpoints protected by role
- Swagger UI for API documentation

## Tech Stack

- Java 21
- Spring Boot 3.2.5 (Web, Security, Data JPA, Validation)
- PostgreSQL
- Redis
- JWT (jjwt 0.12.6)
- Springdoc OpenAPI (Swagger)
- Maven

## Prerequisites

- JDK 21
- Maven
- PostgreSQL running on port 5432
- Redis running on port 6379

## Setup

1. Clone the repository:
   ```
   git clone https://github.com/Samaira014/banking-management.git
   cd banking-management
   ```

2. Create the database in PostgreSQL:
   ```sql
   CREATE DATABASE banking_db;
   ```

3. Create your config file:
   ```
   copy src\main\resources\application.properties.example src\main\resources\application.properties
   ```
   (On Linux or Mac use `cp` instead of `copy`.)

4. Edit `application.properties` and set:
   - `spring.datasource.username` and `spring.datasource.password`
   - `jwt.secret`: a Base64 secret of at least 64 bytes. Generate one by running `SecretKeyGenerator.java`.

5. Start Redis:
   ```
   docker run -d --name redis-server --restart unless-stopped -p 6379:6379 redis:7
   ```

6. Run the app:
   ```
   mvn spring-boot:run
   ```
   The API runs on `http://localhost:8081`.

## API Documentation

Swagger UI: `http://localhost:8081/swagger-ui/index.html`

To call secured endpoints, log in, copy the `accessToken`, click **Authorize** in Swagger and paste the token (without the `Bearer ` prefix).

## Authentication Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/initiate-signup` | Register and send OTPs |
| POST | `/api/auth/verify-otp` | Verify OTPs and create the account |
| POST | `/api/auth/login` | Returns access and refresh tokens |
| POST | `/api/auth/refresh` | Returns a new token pair |
| POST | `/api/auth/logout` | Revokes the refresh token and blacklists the access token |
| POST | `/api/auth/forgot-password` | Sends a reset OTP |
| POST | `/api/auth/reset-password` | Resets the password with the OTP |

## How Authentication Works

1. `POST /api/auth/login` returns `accessToken` and `refreshToken`.
2. Send `Authorization: Bearer <accessToken>` with each request.
3. When the access token expires (401), call `POST /api/auth/refresh` with the refresh token. The old refresh token stops working.
4. `POST /api/auth/logout` deletes the refresh token from Redis and blacklists the access token until it would have expired.

## Project Structure

```
src/main/java/com/banking/bankingmanagement
├── config        Swagger and CORS configuration
├── controller    REST controllers
├── dto           Request and response objects
├── exception     Global exception handler
├── model         JPA entities
├── repository    Spring Data repositories
├── security      JWT filter and security configuration
└── service       Business logic
```

## Configuration Notes

- `application.properties` is not in Git because it holds secrets. Use `application.properties.example` as the template.
- The `uploads/` folder (KYC documents) is not in Git either.

## Frontend

React frontend: https://github.com/Samaira014/Banking-Website

## Author

Samaira: https://github.com/Samaira014
