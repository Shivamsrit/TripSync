# TripSync

TripSync is a Spring Boot REST API for organizing group trips. It lets users plan trip details together, coordinate itineraries, invite other travelers, and track shared expenses.

## Features

- **Accounts and authentication:** user registration and password changes; stateless authentication with JWTs.
- **Administration:** administrator-only user listing and management, including account status and password resets. An optional bootstrap setting can create the first administrator.
- **Trips and membership:** create, view, update, and delete trips; view members, change member roles, and remove members.
- **Invitations:** invite travelers by email and accept or reject invitations using invitation tokens.
- **Itineraries:** create and manage trip itineraries and their activities.
- **Expenses and balances:** record trip expenses and retrieve member balances.
- **Trip documents:** upload documents to a trip and download them later.
- **Database migrations:** Flyway manages the MySQL schema; Hibernate validates the schema at startup.
- **Shared API errors:** application exceptions are handled centrally and returned as structured error responses.

## How it works

1. A user registers, then logs in to receive a signed JWT.
2. The client sends that token in the `Authorization: Bearer <token>` header for protected API requests. The server validates the token and uses the authenticated account to authorize the operation.
3. An authenticated user creates a trip and manages its details and membership. Trip invitations are emailed to invitees, who can respond using the invitation token.
4. Trip members add itineraries and activities, record shared expenses, and retrieve balances. Documents are stored on the server's local filesystem, with their metadata associated with the trip in MySQL.

The API is stateless: authentication is carried by the JWT rather than a server-side login session. Passwords are encoded with BCrypt. Invitation tokens are stored as hashes.

## Technology

- Java 25
- Spring Boot 4
- Spring MVC, Spring Security, Spring Data JPA, and Bean Validation
- MySQL and Flyway
- JWT (JJWT)
- Maven

## Requirements

- JDK 25
- MySQL
- SMTP credentials for invitation email

## Configuration and running

Create the database before starting the application:

```sql
CREATE DATABASE tripsync_db;
```

Configure the required environment variables. For example, in PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/tripsync_db"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-database-password"
$env:JWT_SECRET = "your-long-random-jwt-signing-secret"
$env:MAIL_USERNAME = "your-smtp-account"
$env:MAIL_PASSWORD = "your-smtp-password"
```

Optional settings:

| Variable | Purpose | Default |
| --- | --- | --- |
| `PORT` | HTTP server port | `8080` |
| `ADMIN_BOOTSTRAP_ENABLED` | Create the initial administrator on startup | `false` |
| `ADMIN_BOOTSTRAP_EMAIL` | Initial administrator email | Empty |
| `ADMIN_BOOTSTRAP_PASSWORD` | Initial administrator password | Empty |
| `ADMIN_BOOTSTRAP_FULL_NAME` | Initial administrator display name | `TripSync Admin` |
| `APP_BASE_URL` | Base URL used to construct invitation links | Set this to your client application's URL |
| `DOCUMENT_STORAGE_DIR` | Local directory for uploaded trip documents | `uploads/documents` |
| `DOCUMENT_MAX_SIZE_BYTES` | Maximum document size | `10485760` (10 MB) |

Set the optional bootstrap variables only when you want to create an initial admin account. Keep database, mail, and JWT secrets out of source control. Configure SMTP credentials for the Gmail SMTP server used by the current application settings.

Run the application from this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway applies migrations from `src/main/resources/db/migration` at startup. Hibernate uses schema validation; it does not create or update tables automatically.

## API overview

All endpoints other than the authentication routes require a valid bearer token.

| Area | Routes |
| --- | --- |
| Accounts | `POST /auth/register`, `POST /auth/loginn`, `PATCH /auth/change-password` |
| Trips | `/api/trips` and `/api/trips/{tripId}` |
| Trip members | `/api/trips/{tripId}/members` and nested member-role routes |
| Invitations | `/api/trips/{tripId}/invitations` and its `/accept` and `/reject` routes |
| Itineraries and activities | `/api/trips/{tripId}/itineraries` and nested activity routes |
| Expenses and balances | `POST /api/trips/{tripId}/expenses`, `GET /api/trips/{tripId}/balances` |
| Documents | `POST /api/trips/{tripId}/documents`, `GET /api/trips/{tripId}/documents/{documentId}/download` |
| Admin users | `/api/admin/users` and its nested user-management routes (admin role required) |

The login path is currently spelled `/auth/loginn` in the application controller. Settlement business logic is present, but its controller method is not currently mapped to an HTTP route.

## Tests

Run the test suite with:

```powershell
.\mvnw.cmd test
```

The current test suite includes an application-context smoke test.
