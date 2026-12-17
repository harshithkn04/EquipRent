
# EquipRent 2.0 - Application Workflows

## 1. Account Workflow

```mermaid
flowchart TD
    A[Visit Marketplace] --> B{Authenticated?}
    B -->|No| C[Login or Register]
    C --> D[Verify Contact Details]
    B -->|Yes| E[User Account]
    D --> E
    E <--> F[Rent Products Mode]
    E <--> G[List Products Mode]
    F --> H[Browse and Rent Equipment]
    G --> I[Manage Equipment and Earnings]
```

A single user account supports both modes.
Switching modes does not change the security role.

Email and mobile verification are required before
publishing equipment or submitting rental requests.

## 2. Equipment Listing Workflow

```mermaid
flowchart TD
    A[Switch to List Products] --> B[Owner Dashboard]
    B --> C[Post New Item]
    C --> D[Enter Equipment Information]
    D --> E[Upload Images]
    E --> F[Set Price Deposit and Quantity]
    F --> G[Configure Location and Rental Terms]
    G --> H[Validate Listing]
    H -->|Valid| I[Publish Listing]
    H -->|Invalid| D
    I --> J[Visible in Marketplace]
```

Owners may edit, pause, resume or archive their listings.

Historical rental records must be preserved.

## 3. Rental Workflow

```mermaid
flowchart TD
    A[Select Equipment] --> B[Select Dates and Quantity]
    B --> C{Available?}
    C -->|No| B
    C -->|Yes| D[Submit Rental Request]
    D --> E{Owner Decision}
    E -->|Reject| F[Request Rejected]
    E -->|Approve| G{Inventory Still Available?}
    G -->|No| H[Request Cannot Be Approved]
    G -->|Yes| I[Reserve Inventory]
    I --> J[Payment Pending]
    J --> K{Payment Result}
    K -->|Verified Success| L[Booking Confirmed]
    K -->|Failed Within Window| J
    K -->|Expired| M[Release Inventory]
    L --> N[Confirm Pickup]
    N --> O[Active Rental]
    O --> P[Return Requested]
    P --> Q{Return Accepted?}
    Q -->|Yes| R[Refund Deposit and Record Settlement]
    Q -->|No| S[Dispute Review]
    S --> T[Resolve Refund and Settlement]
    R --> U[Rental Completed]
    T --> U
    U --> V[Submit Review]
```

## 4. Rental States

- REQUESTED
- REJECTED
- PAYMENT_PENDING
- CONFIRMED
- ACTIVE
- RETURN_REQUESTED
- COMPLETED
- CANCELLED
- EXPIRED
- DISPUTED

Owner approval creates a PAYMENT_PENDING reservation
after a successful inventory recheck.

Only authorized participants may perform rental
state transitions.

Invalid state transitions shall be rejected.

## 5. Availability Rules

Rental dates are inclusive calendar days.

Rental duration:

number of days between start date and end date + 1.

The requested quantity must be available on every
day of the requested rental period.

Inventory calculations shall consider:

- Confirmed bookings.
- Active rentals.
- Unexpired payment reservations.
- Owner-blocked availability.
- Unreturned equipment.

Pending requests alone do not reserve inventory.

Inventory shall be checked again during approval.

Transactions and database locking shall prevent
concurrent overbooking.

Expired or cancelled reservations shall release
their reserved inventory.

## 6. Payment Workflow

```mermaid
flowchart TD
    A[Approved Rental] --> B[Calculate Amount on Server]
    B --> C[Create Test Payment Order]
    C --> D[Payment Checkout]
    D --> E[Verify Provider Response]
    E --> F{Payment Verified?}
    F -->|Yes| G[Confirm Payment]
    F -->|No| H[Record Failure or Pending Status]
    G --> I[Confirm Rental]
    I --> J[Generate Test Receipt]
    J --> K[Notify Participants]
```

Payment confirmation shall verify provider status,
signature, expected order and payable amount.

Duplicate callbacks shall not create duplicate
payments or bookings.

Payments received after reservation expiration
shall be reconciled and refunded where necessary,
rather than automatically overbooking equipment.

## 7. Pricing and Revenue

Rental amount:
Daily price x rental days x quantity.

Security deposit:
Deposit per unit x quantity.

Total payable:
Rental amount + security deposit.

Platform commission:
10 percent of rental amount.

Owner earnings:
Rental amount minus platform commission.

Security deposits are excluded from commission.

Monetary calculations shall use BigDecimal and
appropriate rounding to INR currency precision.

Agreed prices and commission rates shall be
recorded with the booking.

## 8. Return and Settlement Workflow

```mermaid
flowchart TD
    A[Active Rental] --> B[Return Requested]
    B --> C[Owner Inspects Equipment]
    C --> D{Condition Accepted?}
    D -->|Yes| E[Refund Security Deposit]
    D -->|No| F[Create Dispute]
    F --> G[Administrator Review]
    G --> H[Determine Refund and Settlement]
    E --> I[Simulated Owner Earnings]
    H --> I
    I --> J[Record Platform Commission]
    J --> K[Complete Rental]
    K --> L[Enable Reviews]
```

Settlement records shall be created only once.

Actual bank transfers and withdrawals are excluded.

## 9. Proposed Business Defaults

- Minimum rental duration: one calendar day.
- Owner approval is required.
- Payment reservation window: 15 minutes.
- Self-rental is prohibited.
- Platform commission: 10 percent.
- Renter service fee: zero.
- Listing charges: zero.
- Initial handover method: self-pickup.
- Pickup confirmation: OTP.
- Cancellation before pickup: full test refund.
- After pickup: return or dispute workflow.
- Extensions require owner approval and availability.
- Reviews require a completed rental.

These are proposed implementation defaults and
may be refined before module development.

## 10. Messaging Workflow

1. User opens an equipment listing.
2. User initiates a conversation with the owner.
3. Conversation is associated with the listing.
4. Participants exchange messages.
5. WebSocket delivers real-time updates.
6. Messages are stored in MySQL.
7. Unread counts and notifications are updated.

Only conversation participants may access messages.

## 11. AI Assistant Workflow

```mermaid
flowchart TD
    A[User Query] --> B[Spring AI Service]
    B --> C[Determine Required Information]
    C --> D[Search Equipment Database]
    C --> E[Retrieve Relevant Documents]
    E --> F[(Qdrant)]
    D --> G[Verified Context]
    F --> G
    G --> H[LLM Generates Response]
    H --> I[Validate and Format Response]
    I --> J[Display Response in React]
```

The AI shall use actual listing prices and availability.

The AI shall not independently confirm bookings,
authorize payments or alter user listings.

## 12. Administrator Workflow

Administrators may manage users, categories, listings,
reports, disputes and financial demonstration records.

Administrative permissions shall be verified on
the backend.

Administrative actions shall be recorded in audit logs.

All workflows described here are planned until
implemented and successfully tested.
