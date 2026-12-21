
# EquipRent 2.0 - REST API Specification

Version: 1.0
Status: Planned
Base URL: http://localhost:8080/api/v1

## 1. API Standards

- Resource-oriented REST APIs.
- JSON request and response bodies.
- Multipart requests for image uploads.
- Appropriate HTTP methods and status codes.
- DTO-based requests and responses.
- Centralized exception handling.
- Server-side input validation.
- Pagination, filtering and sorting.
- JWT authentication for protected endpoints.
- Resource ownership authorization.
- OpenAPI documentation.
- Consistent error responses.
- Idempotent financial operations.

The API contracts in this document are proposed.
Exact DTO fields shall be finalized through tests
before implementing each module.

## 2. Access Levels

PUBLIC:
Accessible without authentication.

USER:
Requires an authenticated user.

VERIFIED USER:
Requires verified email and mobile contact details.

OWNER:
Authenticated owner of the relevant equipment.

RENTER:
Authenticated renter associated with a booking.

PARTICIPANT:
Authorized participant in a rental or conversation.

ADMIN:
Requires the ADMIN authorization role.

OWNER and RENTER are resource-level permissions,
not separate backend security roles.

## 3. System API

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /health | PUBLIC |

The health endpoint shall return application status
without exposing sensitive configuration.

## 4. Authentication APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /auth/register | PUBLIC |
| POST | /auth/login | PUBLIC |
| POST | /auth/refresh | Refresh token |
| POST | /auth/logout | Authenticated session |
| POST | /auth/email/send-verification | USER |
| POST | /auth/email/verify | Verification token |
| POST | /auth/phone/send-otp | USER |
| POST | /auth/phone/verify-otp | USER |
| POST | /auth/forgot-password | PUBLIC |
| POST | /auth/reset-password | Reset token |

Google authentication shall use Spring Security
OAuth 2.0 / OpenID Connect.

OAuth login and callback routes shall be configured
separately from ordinary REST resources.

Passwords shall be hashed using BCrypt.

Authentication tokens and OTP values shall not
be logged or exposed in API responses unnecessarily.

## 5. User Profile APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /users/me | USER |
| PATCH | /users/me | USER |
| POST | /users/me/avatar | USER |
| PATCH | /users/me/password | USER |
| GET | /users/{id}/public-profile | PUBLIC |
| GET | /users/{id}/equipment | PUBLIC |
| GET | /users/{id}/reviews | PUBLIC |

Public profiles shall not expose private phone numbers,
email addresses or exact pickup addresses.

## 6. Category APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /categories | PUBLIC |
| GET | /categories/{slug} | PUBLIC |
| GET | /categories/{slug}/equipment | PUBLIC |

Categories shall be retrieved dynamically.

The initial demo configuration shall contain
24 equipment categories.

## 7. Equipment Marketplace APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /equipment | PUBLIC |
| GET | /equipment/{id} | PUBLIC |
| GET | /equipment/{id}/availability | PUBLIC |
| GET | /equipment/{id}/reviews | PUBLIC |
| GET | /equipment/{id}/similar | PUBLIC |
| GET | /equipment/featured | PUBLIC |
| GET | /equipment/search/suggestions | PUBLIC |
| POST | /equipment/compare | PUBLIC |

Supported search parameters:

- search
- category
- city
- locality
- minPrice
- maxPrice
- condition
- minRating
- startDate
- endDate
- quantity
- page
- size
- sort

Example:

GET /equipment?category=photography&city=Bengaluru&page=0&size=20

The marketplace shall return only publicly available
and active listings.

Pagination size shall have a server-side maximum.

## 8. Owner Equipment Management APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /owner/equipment | USER |
| POST | /owner/equipment | VERIFIED USER |
| PATCH | /owner/equipment/{id} | OWNER |
| POST | /owner/equipment/{id}/images | OWNER |
| DELETE | /owner/equipment/{id}/images/{imageId} | OWNER |
| PATCH | /owner/equipment/{id}/images/order | OWNER |
| PATCH | /owner/equipment/{id}/status | OWNER |
| GET | /owner/equipment/{id}/availability-blocks | OWNER |
| POST | /owner/equipment/{id}/availability-blocks | OWNER |
| DELETE | /owner/equipment/{id}/availability-blocks/{blockId} | OWNER |

Listing states:

- DRAFT
- ACTIVE
- PAUSED
- ARCHIVED
- SUSPENDED

Owners shall not be allowed to remove historical
rental records or override administrative suspensions.

Inventory modifications shall respect existing
reservations and active rentals.

## 9. Wishlist APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /favorites | USER |
| POST | /favorites/{equipmentId} | USER |
| DELETE | /favorites/{equipmentId} | USER |

Duplicate favorites shall be prevented.

Recently viewed equipment may initially be stored
on the frontend.

## 10. Rental APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /rentals/quote | USER |
| POST | /rentals | VERIFIED USER |
| GET | /rentals/my-rentals | USER |
| GET | /rentals/{id} | PARTICIPANT |
| GET | /rentals/{id}/history | PARTICIPANT |
| POST | /rentals/{id}/cancel | PARTICIPANT |
| POST | /rentals/{id}/return-request | RENTER |
| POST | /rentals/{id}/extensions | RENTER |
| GET | /rentals/{id}/extensions | PARTICIPANT |
| POST | /rentals/{id}/disputes | PARTICIPANT |

Rental creation requires:

- Equipment identifier.
- Rental start date.
- Rental end date.
- Requested quantity.
- Optional renter message.

The server shall calculate rental prices,
security deposits and commission.

Users shall not rent their own equipment.

A rental quote does not reserve inventory.

## 11. Owner Rental Management APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /owner/rentals | USER |
| GET | /owner/rentals/requests | USER |
| POST | /owner/rentals/{id}/approve | OWNER |
| POST | /owner/rentals/{id}/reject | OWNER |
| POST | /owner/rentals/{id}/confirm-pickup | OWNER |
| POST | /owner/rentals/{id}/confirm-return | OWNER |
| POST | /owner/rentals/{id}/extensions/{extensionId}/approve | OWNER |
| POST | /owner/rentals/{id}/extensions/{extensionId}/reject | OWNER |

Pickup OTPs shall be available only to the
authorized renter through the relevant booking flow.

Approval shall recheck inventory availability
inside a transaction.

Successful approval temporarily reserves inventory.

## 12. Payment APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /payments/orders | RENTER |
| POST | /payments/verify | RENTER |
| GET | /payments/my-payments | USER |
| GET | /payments/{id} | PARTICIPANT |
| GET | /payments/{id}/receipt | PARTICIPANT |
| GET | /payments/{id}/refunds | PARTICIPANT |
| POST | /payments/webhooks/razorpay | Verified webhook |
| POST | /payments/mock/complete | Authorized demo session |

Mock payment endpoints shall be enabled only
under an appropriate demonstration profile.

Payment verification shall validate:

- Provider order identifier.
- Payment identifier.
- Expected amount.
- Currency.
- Payment status.
- Provider signature.

Webhooks shall require signature verification.

Duplicate events shall be processed idempotently.

Actual card details shall never be collected
or stored by EquipRent.

All payments operate in test mode.

## 13. Reviews APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /rentals/{id}/reviews | PARTICIPANT |
| GET | /rentals/{id}/reviews | PARTICIPANT |
| GET | /reviews/my-reviews | USER |

Reviews require a completed rental.

Ratings must be between one and five.

Duplicate reviews of the same type by the same
participant shall be rejected.

## 14. Messaging APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /conversations | USER |
| GET | /conversations | USER |
| GET | /conversations/{id} | PARTICIPANT |
| GET | /conversations/{id}/messages | PARTICIPANT |
| POST | /conversations/{id}/messages | PARTICIPANT |
| PATCH | /conversations/{id}/read | PARTICIPANT |

WebSocket endpoint:

/ws

Proposed STOMP destinations:

- /app/chat.send
- /user/queue/messages
- /user/queue/notifications

WebSocket connections and subscriptions shall
enforce authentication and participant permissions.

Messages shall be persisted before being delivered
to the receiving participant.

## 15. Notification APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /notifications | USER |
| GET | /notifications/unread-count | USER |
| PATCH | /notifications/{id}/read | USER |
| PATCH | /notifications/read-all | USER |
| GET | /notifications/preferences | USER |
| PATCH | /notifications/preferences | USER |

## 16. Owner Dashboard APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /owner/dashboard | USER |
| GET | /owner/analytics/earnings | USER |
| GET | /owner/analytics/bookings | USER |
| GET | /owner/analytics/equipment | USER |
| GET | /owner/settlements | USER |

Dashboard data shall include:

- Active equipment listings.
- Pending rental requests.
- Active rentals.
- Completed rentals.
- Simulated owner earnings.
- Equipment utilization.
- Booking trends.
- Monthly revenue.

All values shall be calculated from actual
application records.

## 17. AI APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /ai/search | USER |
| POST | /ai/chat | USER |
| POST | /ai/compare | USER |
| POST | /ai/listings/generate-description | USER |
| POST | /ai/listings/suggest-category | USER |
| POST | /ai/listings/suggest-price | USER |
| POST | /ai/agent | USER |
| GET | /ai/conversations | USER |
| GET | /ai/conversations/{id} | Conversation owner |

AI responses shall use verified application data
for equipment prices and availability.

AI services shall support timeout handling,
rate limiting and provider failure handling.

AI shall not independently confirm bookings,
authorize payments or modify listings.

## 18. Reporting APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /equipment/{id}/reports | USER |
| GET | /reports/my-reports | USER |
| GET | /rentals/{id}/disputes | PARTICIPANT |

## 19. Administrator APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /admin/dashboard | ADMIN |
| GET | /admin/users | ADMIN |
| PATCH | /admin/users/{id}/status | ADMIN |
| GET | /admin/equipment | ADMIN |
| PATCH | /admin/equipment/{id}/status | ADMIN |
| POST | /admin/categories | ADMIN |
| PATCH | /admin/categories/{id} | ADMIN |
| GET | /admin/rentals | ADMIN |
| GET | /admin/payments | ADMIN |
| GET | /admin/refunds | ADMIN |
| GET | /admin/settlements | ADMIN |
| GET | /admin/reports | ADMIN |
| PATCH | /admin/reports/{id} | ADMIN |
| GET | /admin/disputes | ADMIN |
| POST | /admin/disputes/{id}/resolve | ADMIN |
| GET | /admin/analytics/revenue | ADMIN |
| GET | /admin/settings/commission | ADMIN |
| PATCH | /admin/settings/commission | ADMIN |
| GET | /admin/audit-logs | ADMIN |

Commission changes shall apply to future bookings.

Previously agreed commission rates shall remain
unchanged for existing bookings.

Administrative operations shall generate audit records.

## 20. HTTP Status Codes

- 200: Successful request.
- 201: Resource created.
- 204: Successful operation without response body.
- 400: Invalid request or validation error.
- 401: Missing or invalid authentication.
- 403: Insufficient permissions.
- 404: Resource not found.
- 409: Business or resource conflict.
- 429: Rate limit exceeded.
- 500: Unexpected server error.
- 503: Temporarily unavailable service.

## 21. Response Standards

Successful responses shall use documented DTOs.

Collection endpoints shall include pagination
metadata where necessary.

Error responses shall follow a consistent
Problem Details-compatible structure.

Errors may include:

- type
- title
- status
- detail
- instance
- field-level validation errors

Internal stack traces and database errors shall
not be exposed to clients.

## 22. API Security

- Validate requests on the backend.
- Enforce JWT authentication where required.
- Enforce resource ownership.
- Protect administrator endpoints.
- Configure appropriate CORS rules.
- Use secure refresh token handling.
- Apply CSRF protection where cookie-based
  authentication requires it.
- Rate-limit sensitive endpoints.
- Validate file uploads.
- Verify external payment callbacks.
- Protect private user information.

Frontend route protection does not replace
backend authorization.

## 23. API Testing Requirements

Each module shall be tested for:

- Successful operations.
- Invalid request data.
- Missing authentication.
- Insufficient authorization.
- Resource ownership violations.
- Missing resources.
- Duplicate records.
- Business rule violations.
- Database consistency.
- External provider failures where applicable.

Financial and inventory operations require
additional concurrency and idempotency tests.

## 24. API Documentation

Swagger / OpenAPI documentation shall be
introduced using compatible dependencies.

The documentation shall describe:

- Endpoints.
- Request DTOs.
- Response DTOs.
- Query parameters.
- Authentication.
- Validation requirements.
- Error responses.

All APIs listed in this specification are planned
until implemented and successfully verified.

## Phase 4 implementation supplement

See [Phase 4 implementation and API contracts](PHASE4_IMPLEMENTATION.md) for login,
session-bound JWT, refresh rotation, logout, profile/avatar, password, verification and Google
code-exchange contracts introduced in this update. Other marketplace endpoints remain planned.
The supplement records verification requirements and demo/production boundaries.
