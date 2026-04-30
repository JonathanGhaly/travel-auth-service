# Travel Auth Service

The **Travel Auth Service** is a core microservice within the broader Travel Platform. It acts as an API facade over Keycloak, handling user authentication, token generation, and token validation. It utilizes modern Spring Boot 3 features, including the synchronous `RestClient` for Keycloak communication and a stateless OAuth2 Resource Server configuration.

## Technology Stack

* **Language:** Java 21
* **Framework:** Spring Boot 3.x
* **Security:** Spring Security, OAuth2 Resource Server (JWT)
* **Identity Provider:** Keycloak
* **HTTP Client:** Spring `RestClient`
* **Build Tool:** Gradle

---

## Configuration & Prerequisites

This service requires a running instance of **Keycloak**. By default, it expects Keycloak to be running locally on port `8080`.

### Keycloak Setup Requirements

To successfully integrate with this service, your Keycloak instance must have the following configured:

* **Realm:** `travel`
* **Client ID:** `travel-api`
* **Client Authentication:** Enabled (if using a client secret) or Disabled (if public). *Note: The application properties currently expect a `client-secret`.*
* **Grant Types:** Standard Flow, Direct Access Grants (required for the `/login` password grant), and Service Accounts Roles.

### Environment Variables

You can override the default `application.yml` properties using the following environment variables:

* `SERVER_PORT` (Default: `8085`)
* `KEYCLOAK_SERVER_URL` (Default: `http://localhost:8080`)
* `KEYCLOAK_REALM` (Default: `travel`)
* `KEYCLOAK_CLIENT_ID` (Default: `travel-api`)
* `KEYCLOAK_CLIENT_SECRET` (Provide your actual secret in production)

---

## Security Architecture

* **Stateless Sessions:** The service is fully stateless. Session creation policy is set to `STATELESS`, and CSRF protection is disabled.
* **Role Mapping:** A custom `JwtAuthConverter` is implemented to extract Keycloak realm roles from the `realm_access.roles` JWT claim and map them to Spring Security `SimpleGrantedAuthority` objects (prefixed with `ROLE_`).
* **CORS:** Cross-Origin Resource Sharing is enabled by default for `http://localhost:3000` to support local frontend development.

---

## API Endpoints

### Public Endpoints

**POST `/auth/login`**
Authenticates a user via Keycloak's password grant type.

* **Request Body:**
```json
{
  "username": "user123",
  "password": "mySecurePassword"
}
```
* **Response:**
```json
{
  "accessToken": "eyJhbGci...",
  "refreshToken": "eyJhbGci...",
  "expiresIn": 300
}
```

**POST `/auth/refresh`**
Refreshes an expired access token using a valid refresh token.

* **Request Body:**
```json
{
  "refreshToken": "eyJhbGci..."
}
```
* **Response:**
```json
{
  "accessToken": "eyJhbGci...",
  "refreshToken": "eyJhbGci...",
  "expiresIn": 300
}
```

### Protected Endpoints (Requires Bearer Token)

**POST `/auth/logout`**
Logs the user out and invalidates the session in Keycloak.

* **Headers:** `Authorization: Bearer <access_token>`
* **Request Body:**
```json
{
  "refreshToken": "eyJhbGci..."
}
```

**GET `/auth/validate`**
Validates the structural integrity and signature of the provided JWT access token.

* **Headers:** `Authorization: Bearer <access_token>`
* **Response:** `true` or `false` (Boolean)

**GET `/auth/me`**
Extracts and returns the claims from the decoded JWT access token.

* **Headers:** `Authorization: Bearer <access_token>`
* **Response:** A JSON object containing all token claims (e.g., `sub`, `preferred_username`, `realm_access`).

---

## Running the Service

**Local Development**
To run the service locally using the Gradle wrapper:

```bash
./gradlew :travel-auth-service:bootRun
```

**Building the JAR**
To build the executable JAR file:

```bash
./gradlew :travel-auth-service:build
```