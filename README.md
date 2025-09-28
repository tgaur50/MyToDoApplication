# MyToDo Application

## Overview
A ToDo backend built with Spring Boot, MongoDB, Redis, and JWT authentication.

## Features
- Login/Signup functionality
- JWT token login+refresh token
- ROLE-BASED authentication based on ADMIN or USER ROLE

## Tech Stack
- Java 17
- Spring Boot (Web, Security, Data MongoDB, Cache/Redis)
- Redis (caching)
- MongoDB (persistence)
- JUnit + Mockito (testing)
- Swagger / OpenAPI (API documentation)

## Setup & Run
1. Clone the repo
2. Configure `application.properties`:
    - MongoDB URL
    - Redis connection
    - JWT secret
3. Run with:
   ```bash
   mvn spring-boot:run
4. Swagger UI available at:
   - http://localhost:8081/swagger-ui/index.html

5. Roles & Permissions
   - USER: CRUD on their own todos
   - ADMIN: CRUD on all users, can restore todos

6. Design Decisions
   - JWT + Refresh tokens: stateless, scalable auth.
   - Redis cache: TTL-based, invalidated on mutation.
   - Soft delete: allows restoring & auditing.
   - Swagger UI: self-documenting APIs.

7. Testing
   - Unit tests with JUnit + Mockito
   - Example test cases for service layer