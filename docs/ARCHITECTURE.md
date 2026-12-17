
# EquipRent 2.0 - System Architecture

## 1. Architecture Overview

EquipRent follows a modular monolithic architecture.

The application consists of a React frontend, a Spring Boot
backend, a MySQL relational database, a vector database,
external AI providers and a test payment gateway.

The original Java backend shall remain preserved during
the Spring Boot migration.

## 2. System Architecture Diagram

```mermaid
flowchart TD
    U[User] --> FE[React Frontend]
    A[Administrator] --> FE

    FE <-->|REST APIs and WebSocket| SEC[Spring Security]
    SEC --> CTRL[Spring MVC Controllers]
    CTRL --> SVC[Business Services]

    SVC --> REP[Spring Data JPA]
    REP --> ORM[Hibernate and JDBC]
    ORM --> DB[(MySQL)]

    SVC --> PAY[Payment Module]
    PAY <--> RAZOR[Razorpay Test Mode]

    SVC --> AI[Spring AI]
    AI <--> LLM[Gemini or OpenAI]
    AI <--> VECTOR[(Qdrant Vector Database)]
    AI --> SVC

    SVC --> CHAT[WebSocket Messaging]
    SVC --> MAIL[Email Notifications]
    SVC --> STORAGE[Image Storage]
    STORAGE --> S3[AWS S3]
```

## 3. Presentation Layer

Technologies:

- React.js
- JavaScript
- HTML5 and CSS3
- Tailwind CSS
- Motion (Framer Motion)
- React Router
- Zustand
- TanStack Query
- Axios
- Lucide React
- Recharts
- React Hook Form
- Zod
- Sonner
- Vite

Responsibilities:

- Render the marketplace and equipment details.
- Provide renter and owner mode switching.
- Provide authentication interfaces.
- Display booking and payment workflows.
- Provide owner and administrator dashboards.
- Manage client-side state.
- Communicate with backend APIs.
- Display validation, loading and error states.
- Implement responsive layouts and animations.
- Support real-time communication.

The frontend shall not contain authoritative pricing,
authorization or inventory reservation logic.

## 4. Application Layer

Technologies:

- Java 25
- Spring Boot 4.1.3
- Spring Framework
- Spring MVC
- Jakarta Validation
- Maven

Responsibilities:

- Receive and validate HTTP requests.
- Execute business logic.
- Manage database transactions.
- Enforce resource ownership.
- Integrate external services.
- Return structured API responses.
- Handle exceptions consistently.

## 5. Backend Package Structure

The backend shall use feature-based package organization.

com.equiprent
    EquiprentApplication.java
    common/
        config/
        exception/
        response/
        validation/
    security/
    auth/
    user/
    category/
    equipment/
    rental/
    payment/
    settlement/
    review/
    favorite/
    messaging/
    notification/
    analytics/
    storage/
    moderation/
    admin/
    ai/

Each feature may contain its own controller, service,
repository, entity and DTO packages when required.

Packages shall be created incrementally as features
are implemented.

## 6. Business Modules

Authentication:
Registration, login, OTP, OAuth, access tokens,
refresh tokens and password recovery.

User:
User profiles, contact verification and account settings.

Equipment:
Categories, listings, images, specifications, search,
filtering, pagination and inventory management.

Rental:
Rental requests, availability, approval, booking,
pickup, return, cancellation and extension workflows.

Payment:
Mock and Razorpay test payment providers,
payment verification, refunds and transaction history.

Settlement:
Platform commission, owner earnings and simulated
financial settlement records.

Communication:
Conversations, messages and notifications.

Review:
Equipment and participant ratings.

Administration:
User management, moderation, category management,
reports, disputes and audit logs.

AI:
Natural language search, semantic search, RAG,
listing generation and tool calling.

Analytics:
Owner dashboard statistics and platform revenue reports.

## 7. Data Access Layer

Technologies:

- Spring Data JPA
- Hibernate
- JDBC
- MySQL
- Flyway

Responsibilities:

- Persist application data.
- Map Java entities to relational tables.
- Manage entity relationships.
- Execute database queries.
- Support sorting and pagination.
- Enforce database constraints.
- Manage schema migrations.
- Support transactional operations and locking.

Development database: equipment_rental

Testing shall use an isolated database or an isolated
Testcontainers MySQL instance.

Existing EventHub databases shall remain untouched.

## 8. Security Architecture

Backend authorization roles:

- USER
- ADMIN

Renter and owner are frontend operating modes,
not separate backend security roles.

Security technologies:

- Spring Security
- JWT
- BCrypt
- OAuth 2.0 / OpenID Connect
- Jakarta Validation

Security requirements:

- Authenticate protected requests.
- Validate resource ownership on the backend.
- Restrict administrative endpoints.
- Use short-lived access tokens.
- Secure and rotate refresh tokens.
- Rate-limit authentication attempts.
- Protect sensitive configuration.
- Restrict image upload types and sizes.
- Prevent exposure of private user information.
- Record administrative actions.

Government identity verification is excluded.

## 9. Payment Architecture

The payment module shall support two implementations:

- MockPaymentProvider
- RazorpayPaymentProvider

Both providers shall implement a common payment
interface and use the same booking business logic.

The server shall calculate the payment amount.

Payment confirmation shall require verified
provider information.

Duplicate payment events shall be processed
idempotently.

All payments and owner settlements shall operate
in demonstration mode.

## 10. AI Architecture

Technologies:

- Spring AI
- Gemini API
- OpenAI API as an alternative provider
- Qdrant
- Embeddings
- RAG
- Structured Outputs
- Tool Calling

MySQL shall remain the authoritative source for
equipment prices, inventory and rental availability.

Qdrant shall store searchable vector embeddings
for equipment descriptions and rental policy documents.

AI tools shall enforce user authorization.

AI-generated content shall not independently
authorize payments, confirm bookings or modify listings.

## 11. Storage Architecture

A common storage interface shall support:

- Local file storage for development.
- AWS S3 storage for approved cloud deployment.

Equipment photographs and profile images shall
be validated before storage.

Sensitive files shall not be publicly accessible.

## 12. API Architecture

Base path: /api/v1

API design principles:

- Resource-oriented REST endpoints.
- Appropriate HTTP methods.
- Standard HTTP status codes.
- Consistent JSON responses.
- Request and response DTOs.
- Centralized exception handling.
- Input validation.
- Pagination and sorting.
- Authentication and resource-level authorization.
- OpenAPI documentation.

The original backend API shall remain preserved
until the new React integration is verified.

## 13. Environment Architecture

Local development:

- Spring Boot backend: port 8080.
- React development server: port 5173.
- MySQL: port 3306.
- Mock integrations where necessary.

Testing:

- Isolated test configuration.
- Isolated database.
- Mock external payment and AI services.
- Automated regression tests.

Demonstration deployment:

- Docker containers.
- AWS infrastructure if approved.
- HTTPS.
- Test payment credentials only.
- Clearly identified demonstration data.

## 14. Configuration Management

Application configuration shall use Spring profiles
and environment variables.

Secrets shall never be committed to GitHub.

An example environment configuration shall be
provided without real credentials.

## 15. Testing Architecture

- JUnit for unit tests.
- Mockito for mocked dependencies.
- MockMvc for REST API tests.
- Spring Boot Test for integration tests.
- Testcontainers for database integration.
- Vitest for frontend unit tests.
- React Testing Library for component tests.
- Playwright for end-to-end tests.

Test-driven development shall be followed
where applicable.

## 16. Deployment Architecture

```mermaid
flowchart TD
    DEV[Local Development] --> GIT[GitHub Repository]
    GIT --> CI[GitHub Actions]
    CI --> TEST[Automated Tests]
    TEST --> BUILD[Application Build]
    BUILD --> DOCKER[Docker Images]
    DOCKER --> EC2[AWS EC2]
    EC2 --> RDS[(AWS RDS)]
    EC2 --> S3[AWS S3]
    EC2 --> CW[CloudWatch]
```

Cloud deployment and paid services require
separate cost approval.

## 17. Architectural Principles

- Separation of concerns.
- Modular monolithic architecture.
- Reusable components.
- Dependency injection.
- Secure configuration.
- Transactional consistency.
- Resource ownership authorization.
- Testability.
- Maintainability.
- Accessibility.
- Incremental development.

This document defines the planned architecture.
Implementation details may evolve through verified
development decisions.
