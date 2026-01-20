<!-- # Business Management System (BMS)

## Configure Neon Postgres

Set these environment variables (example for Neon pooler URL):

```bash
export DB_URL="jdbc:postgresql://ep-young-moon-ah2q766o-pooler.c-3.us-east-1.aws.neon.tech:5432/neondb?sslmode=require"
export DB_USERNAME="neondb_owner"
export DB_PASSWORD="YOUR_PASSWORD"
export JWT_SECRET="CHANGE_ME_TO_A_LONG_RANDOM_SECRET_AT_LEAST_32_CHARS"
```

> Note: Do **not** include `channel_binding=require` in the JDBC URL. That option is for `psql/libpq` and is not reliably supported by JDBC.

Run:
```bash
mvn spring-boot:run
```

Swagger:
- http://localhost:8080/swagger-ui.html -->





# BMS – Multi-Tenant Business Management System  
Enterprise-Grade Spring Boot REST API (Java 17)

---

## Overview

**BMS (Business Management System)** is a production-ready, multi-tenant backend application built using **Spring Boot 3** and **Java 17**, following **enterprise backend best practices**.

The system enables organizations to manage **companies, clients, projects, and feature-based pricing**, while enforcing **strict tenant isolation**, **JWT-based authentication**, and **role-based authorization**.

This project is intentionally designed to resemble a **real-world internal product backend**, not a simple CRUD demo, making it highly suitable for **GitHub portfolios, resumes, and technical interviews**.

---

## Key Objectives

This project demonstrates how to:

- Design and implement **multi-tenant architectures**
- Enforce **company-level data isolation**
- Secure APIs using **JWT and Spring Security**
- Apply **role-based access control (RBAC)**
- Implement **real business rules** (pricing, lifecycle)
- Structure applications using **clean layered architecture**
- Build **maintainable, scalable Spring Boot systems**

---

## Domain Model
```
Company
└── Client
└── Project
└── Feature
```

yaml
Copy code

### Entity Responsibilities

### Company
- Represents a tenant
- Owns multiple clients

### Client
- Belongs to exactly one company
- Owns multiple projects

### Project
- Belongs to one client
- Has a lifecycle state
- Maintains an automatically calculated total cost

### Feature
- Belongs to one project
- Contributes to project cost using pricing rules

---

## Security Architecture

### Authentication
- Stateless authentication using **JWT**
- Passwords hashed using **BCrypt**
- Custom JWT authentication filter
- Token validation on every request

### Authorization (RBAC)

| Role | Description |
|-----|-------------|
| SUPER_ADMIN | Full access across all companies |
| COMPANY_ADMIN | Full access within own company |
| CLIENT_USER | Read-only access within own company |

### Authorization Rules
- COMPANY_ADMIN and CLIENT_USER are restricted by `companyId`
- SUPER_ADMIN bypasses tenant restrictions
- CLIENT_USER cannot create, update, or delete data

---

## Business Logic

### Feature Pricing

Each feature supports two pricing models:

- **FIXED**
  - Uses a fixed price value
- **HOURLY**
  - Calculated as `hourlyRate × hours`

### Automatic Project Cost Calculation
The project `totalCost` is recalculated automatically when:
- A feature is created
- A feature is updated
- A feature is deleted

This logic is enforced at the **service layer**, not the controller.

---

## Project Lifecycle Management

Projects follow a strict lifecycle:

DRAFT → ACTIVE → COMPLETED → ARCHIVED

yaml
Copy code

- Invalid transitions are rejected
- Lifecycle enforcement is implemented in the service layer
- Ensures data consistency and predictable business behavior

---

## Architecture & Design

### Package Structure

controller → REST endpoints
service → business logic
repository → data access
dto → API contracts
entity → JPA entities
mapper → DTO ↔ Entity mapping
security → JWT & Spring Security
exception → global error handling
config → application configuration

yaml
Copy code

### Design Principles
- Controllers are thin
- Business logic resides in services
- Entities are never exposed directly
- DTO-based API contracts
- Centralized exception handling
- Pagination and sorting supported across list endpoints
- Soft delete implemented using an `active` flag

---

## Technology Stack

- Java 17
- Spring Boot 3
- Spring Security (JWT)
- Spring Data JPA (Hibernate)
- PostgreSQL (Neon compatible)
- Maven
- Lombok
- Swagger / OpenAPI (springdoc-openapi)

---

## Persistence Layer

- PostgreSQL relational database
- Hibernate ORM
- Soft deletes using `active` flag
- Auditing fields:
  - `createdAt`
  - `updatedAt`

---

## API Documentation

Swagger is enabled for API discovery and testing.

- Swagger UI  
  `http://localhost:8080/swagger-ui/index.html`

- OpenAPI JSON  
  `http://localhost:8080/v3/api-docs`

---

## Configuration

### Environment Variables (Recommended)

```bash
export DB_URL="jdbc:postgresql://<host>:5432/neondb?sslmode=require"
export DB_USERNAME="db_user"
export DB_PASSWORD="db_password"
export JWT_SECRET="CHANGE_ME_TO_A_LONG_RANDOM_SECRET"
Do not use channel_binding=require in JDBC URLs (not supported by JDBC drivers).

Running the Application

mvn clean spring-boot:run
Application runs on:


http://localhost:8080
Initial SUPER_ADMIN Bootstrap
For security reasons, SUPER_ADMIN cannot be created via API.

Create the first SUPER_ADMIN directly in the database (one-time operation):


CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO users (username, password_hash, role, company_id, active, created_at, updated_at)
VALUES (
  'superadmin',
  crypt('superadmin123', gen_salt('bf')),
  'SUPER_ADMIN',
  NULL,
  true,
  now(),
  now()
);
Authentication Flow
Login
POST /auth/login


```
{
  "username": "superadmin",
  "password": "superadmin123"
}
```

Use the returned token for authenticated requests:

```
Authorization: Bearer <JWT_TOKEN>
Typical Usage Flow
Login as SUPER_ADMIN
```

Create Company
Register COMPANY_ADMIN
Login as COMPANY_ADMIN

Create Clients
Create Projects

Add Features (FIXED / HOURLY)

Verify automatic project cost calculation
Move project through lifecycle

Optionally create CLIENT_USER for read-only access

Pagination & Sorting
All list endpoints support pagination and sorting.

Examples:
GET /companies?page=0&size=20&sort=id,desc
GET /clients?page=0&size=20
GET /projects?page=0&size=20
GET /features?projectId=1&page=0&size=20
```

Testing
``` mvn test ```
Uses H2 in-memory database

No external database required for tests

Service layer unit tests and controller integration tests included
