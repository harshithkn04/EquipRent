
# EquipRent 2.0 - Database Design

## 1. Database Overview

EquipRent uses MySQL as its authoritative relational database.

Technologies:

- MySQL
- Spring Data JPA
- Hibernate
- JDBC
- Flyway
- Testcontainers

Development database: equipment_rental

Testing database: equipment_rental_test or an isolated
Testcontainers MySQL instance.

Existing EventHub databases must remain untouched.

## 2. Database Standards

- InnoDB storage engine.
- UTF8MB4 character encoding.
- BIGINT primary keys.
- Snake case table and column names.
- Foreign key constraints.
- DECIMAL for monetary values.
- Java BigDecimal for financial calculations.
- UTC storage for timestamps.
- Asia/Kolkata for initial rental calendar rules.
- Version-controlled Flyway migrations.
- Indexed foreign keys and frequently queried fields.

## 3. Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| USER_PROFILES : has
    USERS ||--o{ USER_IDENTITIES : authenticates
    USERS ||--o{ VERIFICATION_TOKENS : receives
    USERS ||--o{ REFRESH_TOKENS : owns

    USERS ||--o{ EQUIPMENT : lists
    CATEGORIES ||--o{ EQUIPMENT : contains
    EQUIPMENT ||--o{ EQUIPMENT_IMAGES : has
    EQUIPMENT ||--o{ AVAILABILITY_BLOCKS : has

    USERS ||--o{ FAVORITES : saves
    EQUIPMENT ||--o{ FAVORITES : saved_as

    USERS ||--o{ RENTALS : rents
    USERS ||--o{ RENTALS : lends
    EQUIPMENT ||--o{ RENTALS : booked_for
    RENTALS ||--o{ RENTAL_STATUS_HISTORY : tracks
    RENTALS ||--o{ RENTAL_EXTENSIONS : has
    RENTALS ||--o{ HANDOVER_RECORDS : records

    RENTALS ||--o{ PAYMENTS : receives
    PAYMENTS ||--o{ REFUNDS : generates
    RENTALS ||--o| SETTLEMENTS : settles
    PAYMENTS o|--o{ PAYMENT_WEBHOOK_EVENTS : reconciles

    EQUIPMENT ||--o{ CONVERSATIONS : concerns
    USERS ||--o{ CONVERSATIONS : participates
    CONVERSATIONS ||--o{ MESSAGES : contains
    USERS ||--o{ MESSAGES : sends
    USERS ||--o{ NOTIFICATIONS : receives

    RENTALS ||--o{ REVIEWS : enables
    USERS ||--o{ REVIEWS : writes
    USERS ||--o{ REPORTS : submits
    RENTALS ||--o{ DISPUTES : may_have
    USERS ||--o{ AUDIT_LOGS : performs

    USERS ||--o{ AI_CONVERSATIONS : starts
    AI_CONVERSATIONS ||--o{ AI_MESSAGES : contains
```

## 4. Authentication and User Tables

### users

- id: BIGINT primary key
- name: VARCHAR(100)
- email: VARCHAR(255), unique
- password_hash: VARCHAR(255), nullable for OAuth-only accounts
- phone: VARCHAR(20), unique when provided
- role: USER or ADMIN
- email_verified: BOOLEAN
- phone_verified: BOOLEAN
- account_status: VARCHAR(20)
- created_at: DATETIME
- updated_at: DATETIME

### user_profiles

- id
- user_id, unique foreign key
- profile_image_url
- bio
- city
- locality
- created_at
- updated_at

### user_identities

- id
- user_id
- provider
- provider_subject
- created_at

Unique constraint on provider and provider_subject.

### verification_tokens

- id
- user_id
- purpose
- token_hash
- expires_at
- consumed_at
- attempt_count
- created_at

### refresh_tokens

- id
- user_id
- token_hash
- expires_at
- revoked_at
- created_at

Sensitive authentication tokens shall not be stored
as plaintext.

## 5. Equipment Marketplace Tables

### categories

- id
- name
- slug, unique
- description
- icon
- image_url
- active
- display_order
- created_at

### equipment

- id
- owner_id
- category_id
- title
- description
- specifications: JSON
- daily_price: DECIMAL(12,2)
- security_deposit: DECIMAL(12,2)
- total_quantity: INT
- condition_status
- city
- locality
- latitude
- longitude
- rental_terms
- listing_status
- is_demo
- created_at
- updated_at

Listing states:

- DRAFT
- ACTIVE
- PAUSED
- ARCHIVED
- SUSPENDED

### equipment_images

- id
- equipment_id
- storage_key
- image_url
- display_order
- is_primary
- created_at

### availability_blocks

- id
- equipment_id
- start_date
- end_date
- blocked_quantity
- reason
- created_at

### favorites

- id
- user_id
- equipment_id
- created_at

Unique constraint on user_id and equipment_id.

## 6. Rental Tables

### rentals

- id
- booking_reference, unique
- equipment_id
- renter_id
- owner_id
- start_date
- end_date
- quantity
- rental_days
- daily_price: DECIMAL(12,2)
- rental_amount: DECIMAL(12,2)
- security_deposit: DECIMAL(12,2)
- total_amount: DECIMAL(12,2)
- commission_rate: DECIMAL(5,2)
- platform_commission: DECIMAL(12,2)
- owner_earnings: DECIMAL(12,2)
- status
- payment_expires_at
- created_at
- updated_at

### rental_status_history

- id
- rental_id
- previous_status
- new_status
- changed_by
- reason
- created_at

### rental_extensions

- id
- rental_id
- previous_end_date
- requested_end_date
- additional_amount
- status
- created_at
- updated_at

### handover_records

- id
- rental_id
- handover_type
- confirmed_by
- otp_hash
- otp_expires_at
- condition_notes
- evidence_reference
- confirmed_at
- created_at

Handover types:

- PICKUP
- RETURN

## 7. Payment Tables

### payments

- id
- rental_id
- provider
- provider_order_id
- provider_payment_id
- idempotency_key
- amount: DECIMAL(12,2)
- currency
- payment_method
- payment_status
- created_at
- paid_at

Provider payment identifiers and idempotency keys
shall have appropriate unique constraints.

### refunds

- id
- payment_id
- provider_refund_id
- amount: DECIMAL(12,2)
- reason
- refund_status
- idempotency_key
- created_at
- completed_at

Refund totals shall not exceed the captured payment amount.

### settlements

- id
- rental_id, unique
- owner_id
- rental_amount
- commission_amount
- owner_amount
- settlement_status
- settled_at

All owner settlements are simulated.

### payment_webhook_events

- id
- provider
- provider_event_id
- payment_id, nullable until reconciled
- event_type
- processing_status
- received_at
- processed_at

Unique constraint on provider and provider_event_id.

## 8. Communication Tables

### conversations

- id
- equipment_id
- participant_one_id
- participant_two_id
- created_at
- updated_at

Participants must be different users.

### messages

- id
- conversation_id
- sender_id
- message_content
- read_at
- created_at

Only conversation participants may access messages.

### notifications

- id
- user_id
- notification_type
- title
- message
- reference_type
- reference_id
- read_at
- created_at

## 9. Reviews and Moderation Tables

### reviews

- id
- rental_id
- reviewer_id
- reviewee_id
- equipment_id
- review_type
- rating
- comment
- created_at

Rating must be between 1 and 5.

Reviews are permitted only for completed rentals.
Duplicate reviews of the same type by the same
participant shall be prevented.

### reports

- id
- reporter_id
- equipment_id
- reason
- description
- status
- reviewed_by
- created_at
- resolved_at

### disputes

- id
- rental_id
- raised_by
- reason
- description
- status
- resolution
- resolved_by
- created_at
- resolved_at

### audit_logs

- id
- actor_id
- action
- resource_type
- resource_id
- details
- created_at

Audit records must not contain passwords, tokens
or private payment credentials.

## 10. Artificial Intelligence Tables

### ai_conversations

- id
- user_id
- title
- created_at
- updated_at

### ai_messages

- id
- conversation_id
- message_role
- message_content
- model_provider
- created_at

Qdrant shall separately store vector embeddings
for equipment descriptions and rental policy documents.

MySQL remains authoritative for rental prices,
inventory, user permissions and booking records.

## 11. Inventory Management

Rental dates use inclusive calendar-day counting.

Availability calculations shall consider:

- Confirmed rentals.
- Active rentals.
- Unexpired payment reservations.
- Owner-blocked quantities.
- Equipment awaiting return.

The maximum reserved quantity on any requested
day determines available capacity for the period.

Pending rental requests alone do not reserve stock.

Inventory must be checked again when the owner
approves a request.

Inventory-changing transactions shall use a consistent
locking strategy to prevent concurrent overbooking.

Overdue unreturned equipment must remain unavailable
until its return is confirmed.

Expired and cancelled reservations release inventory.

Users cannot rent their own equipment.

## 12. Financial Rules

Rental amount:

Daily price x quantity x rental days.

Security deposit:

Deposit per unit x quantity.

Total payable:

Rental amount + security deposit.

Platform commission:

10 percent of rental amount.

Owner earnings:

Rental amount minus commission.

Agreed price and commission values shall be stored
with the booking.

Security deposits are excluded from commission.

Duplicate payment processing, refunds and settlements
shall be prevented using database constraints and
idempotent business operations.

Actual bank transfers are excluded.

## 13. Indexes and Constraints

Required indexes include:

- Unique user email.
- Unique category slug.
- Equipment category and listing status.
- Equipment city and listing status.
- Rental equipment and date range.
- Rental owner and status.
- Rental renter and status.
- Payment rental and status.
- Message conversation and creation time.
- Notification user and read status.

Database constraints shall prevent:

- Negative prices.
- Negative inventory.
- Invalid rental dates.
- Invalid quantities.
- Duplicate financial records.
- Invalid foreign key references.

Business validations that span multiple records
shall also be enforced in the service layer.

## 14. Database Migration Strategy

Flyway migrations shall be created incrementally
when the corresponding modules are implemented.

Migration files shall be stored in:

src/main/resources/db/migration/

Applied migrations shall not be modified.

Subsequent schema changes shall use new migrations.

Hibernate schema validation shall be enabled after
the initial database integration is configured.

## 15. Demonstration Data

The demo profile shall include:

- 24 equipment categories.
- 20 listings per category.
- 480 total demonstration listings.
- Fictional owner and renter accounts.
- Equipment photographs with permitted usage.
- Bengaluru-focused demonstration locations.
- Sample reviews and rentals.
- Sample payment and settlement records.

The seed process shall be repeatable and shall
not create duplicate records.

Demonstration data shall not be automatically
loaded in non-demo deployments.

## 16. Database Testing Strategy

- Repository integration tests.
- Flyway migration tests.
- Foreign key constraint tests.
- Unique constraint tests.
- Transaction rollback tests.
- Concurrent booking tests.
- Date-based availability tests.
- Payment idempotency tests.
- Refund calculation tests.
- Seed data consistency tests.

Tests shall use isolated database environments.

This document describes the proposed logical design.
Exact SQL definitions, data types and constraints
will be finalized as each module is implemented.

## Phase 4 migration V3

V3 adds auth_sessions (UUID id, user_id, expiry, revocation, creation),
refresh_tokens (user and session FKs, unique SHA-256 hash, expiry/revocation/creation),
verification_tokens (purpose/hashed token, expiry, consumed timestamp, attempts, creation)
and user_identities (provider-subject uniqueness and user-provider uniqueness).
No previous migration is modified. Refresh and challenge records use parameterized JDBC
with transactional user/session locking; user and profile entities remain JPA-managed.
See PHASE4_IMPLEMENTATION.md for lifecycle and cleanup decisions.
