
# EquipRent 2.0 - Software Requirements Specification

Version: 1.0
Project: AI-Powered Peer-to-Peer Equipment Rental Marketplace
Developer: Harshith K N
Development Branch: equiprent-v2
Status: Planned / Under Development

## 1. Project Overview

EquipRent is a peer-to-peer equipment rental marketplace
that allows individuals to rent equipment from other users
and earn money by listing their own equipment.

The platform follows a unified account system inspired by
marketplaces such as OLX, combined with rental booking,
inventory management, test payments, real-time communication
and AI-powered equipment discovery.

Tagline: Rent What You Need. Earn From What You Own.

## 2. Project Objectives

- Build a complete Java full-stack application.
- Implement realistic equipment rental workflows.
- Provide a professional, animated and responsive UI.
- Implement secure authentication and authorization.
- Prevent concurrent overbooking of equipment.
- Integrate test payments and simulated settlements.
- Implement AI-powered search and rental assistance.
- Follow Test-Driven Development wherever applicable.
- Implement automated testing and CI/CD.
- Create a demonstrable software engineering portfolio project.

## 3. User Account System

The application shall support two authorization roles:

- USER
- ADMIN

A USER can operate in two frontend modes:

- Rent Products
- List Products

Both modes shall use the same account, profile and
authentication session.

Switching modes shall not require another login or change
the user's backend authorization role.

Administrators shall have a separate protected portal.

## 4. Authentication and Security

- Email and password registration.
- Email verification.
- Mobile OTP verification using test mode if necessary.
- Google OAuth 2.0 / OpenID Connect authentication.
- JWT access tokens and refresh tokens.
- BCrypt password hashing.
- Forgot password and password reset.
- Role-based access control.
- Resource ownership authorization.
- Input validation.
- Rate limiting.
- Secure environment variables.
- Administrative audit logging.

Government identity documents, Aadhaar, PAN, facial
recognition and bank account verification are excluded.

## 5. Marketplace Requirements

- Public equipment marketplace.
- Equipment categories.
- Keyword search.
- Location-based filtering.
- Rental date filtering.
- Price range filtering.
- Equipment condition filtering.
- Rating-based filtering.
- Sorting and pagination.
- Equipment details page.
- Product image gallery.
- Availability calendar.
- Saved equipment.
- Recently viewed equipment.
- Equipment comparison.
- Public owner profiles.
- Listing reporting.
- AI-powered search.

## 6. Equipment Categories

The initial platform shall support 24 categories:

1. Photography
2. Videography
3. Computers and Laptops
4. Electronics
5. Gaming
6. Audio Equipment
7. Musical Instruments
8. Power Tools
9. Hand Tools
10. Construction Equipment
11. Gardening
12. Cleaning Equipment
13. Camping
14. Hiking and Outdoor
15. Sports
16. Fitness Equipment
17. Travel Accessories
18. Office Equipment
19. Home Appliances
20. Furniture
21. Event and Party Equipment
22. Lighting Equipment
23. Bicycles
24. Projectors

Administrators shall be able to manage categories dynamically.

## 7. Demonstration Data

- 24 equipment categories.
- 20 demonstration listings per category.
- 480 total demonstration listings.
- Fictional demonstration user accounts.
- Realistic equipment descriptions and prices.
- Licensed or otherwise permitted product images.
- Sample rental records, reviews and notifications.
- Bengaluru-focused initial demonstration locations.
- Support for additional Indian cities.

Demonstration data shall be clearly identified and generated
through a repeatable database seeding mechanism.

## 8. Renter Functionality

- Browse and search equipment.
- View equipment specifications and images.
- Select rental dates and quantity.
- Calculate rental cost.
- Check equipment availability.
- Contact equipment owners.
- Submit rental requests.
- Complete test payments.
- View upcoming and active rentals.
- Track rental status.
- Request cancellation.
- Request rental extensions.
- Confirm equipment pickup.
- Initiate equipment returns.
- View deposit refunds.
- Download rental receipts.
- Submit reviews after completed rentals.
- Report listings or raise disputes.

Users shall not be permitted to rent their own equipment.

## 9. Owner Functionality

- Access owner dashboard.
- Create and publish equipment listings.
- Upload multiple equipment images.
- Set rental price and refundable deposit.
- Configure equipment quantity.
- Specify equipment condition and location.
- Add specifications and rental terms.
- Generate listing descriptions using AI.
- Edit, pause, resume and archive listings.
- Manage equipment availability.
- Block unavailable dates.
- Accept or reject rental requests.
- Confirm equipment handover.
- Verify equipment returns.
- View rental and transaction history.
- View simulated earnings.
- View revenue and inventory analytics.
- Communicate with renters.
- Submit participant reviews.

Listings associated with rental history shall not be
permanently deleted through ordinary owner operations.

## 10. Rental Management

Rental workflow:

1. Renter selects equipment, dates and quantity.
2. Application validates availability.
3. Renter submits rental request.
4. Owner accepts or rejects request.
5. Approved request temporarily reserves inventory.
6. Renter completes test payment.
7. Booking is confirmed.
8. Equipment handover is confirmed.
9. Rental becomes active.
10. Renter initiates return.
11. Owner verifies returned equipment.
12. Refund and settlement are processed.
13. Rental is completed.
14. Participants may submit reviews.

Inventory availability shall be calculated using overlapping
rental dates and reserved quantities.

Database transactions and locking shall prevent
concurrent overbooking.

Invalid rental status transitions shall be rejected.

## 11. Payments and Platform Revenue

Payment providers:

- Razorpay Test Mode.
- Internal mock payment provider.

Business model:

- Free account registration.
- Free equipment listings.
- No additional renter service fee.
- 10 percent platform commission on rental charges.
- 90 percent rental earnings allocated to the owner.
- Refundable security deposits excluded from commission.

Payment functionality:

- Server-side payment order creation.
- Test payment checkout.
- Payment signature verification.
- Webhook verification.
- Payment retries.
- Failed payment handling.
- Payment expiration.
- Duplicate payment prevention.
- Refund processing.
- Simulated owner settlements.
- Transaction history.
- Downloadable test payment receipts.
- Owner earnings dashboard.
- Administrator revenue dashboard.

Actual money transfers, live payments and real bank
withdrawals are excluded.

## 12. Communication and Notifications

- Listing-specific conversations.
- Real-time WebSocket messaging.
- Conversation history.
- Unread message counts.
- In-app notifications.
- Email notifications.
- Booking approval and rejection notifications.
- Payment confirmation notifications.
- Pickup and return reminders.
- Notification preferences.

## 13. User Profile and Reputation

- Personal profile.
- Profile photograph.
- Email and mobile verification status.
- Public equipment listings.
- Ratings and reviews.
- Completed rental count.
- Member joining date.
- Account settings.
- Password management.
- Saved equipment.
- Rental and owner activity history.

Private contact information and exact pickup addresses
shall not be publicly displayed.

Contact verification shall not be represented as
government identity verification.

## 14. Administrator Functionality

- Protected administrator dashboard.
- User management.
- Account suspension.
- Equipment listing moderation.
- Category management.
- Rental monitoring.
- Payment and refund monitoring.
- Platform commission management.
- Revenue analytics.
- Reports and dispute management.
- Administrative audit logs.
- Exportable reports.

## 15. Artificial Intelligence

AI functionality for renters:

- Natural language equipment search.
- Semantic equipment search.
- Equipment recommendations.
- Equipment comparison.
- Rental policy chatbot.
- Availability and price assistance.

AI functionality for owners:

- Equipment description generation.
- Listing title suggestions.
- Category and tag recommendations.
- Review summarization.
- Pricing suggestions when sufficient data exists.

Technical requirements:

- Spring AI.
- Gemini API.
- OpenAI API as an alternative provider.
- Prompt engineering.
- Structured outputs.
- Retrieval-Augmented Generation (RAG).
- Embeddings.
- Qdrant vector database.
- Tool calling.
- Multi-step AI agent workflows.

Actual prices and availability shall be retrieved from
verified application data.

AI shall not independently authorize payments,
confirm bookings or modify user listings.

## 16. UI and UX Requirements

The application shall use a premium green-and-white
design consistent with the approved UI mockups.

Color palette:

- Primary Green: #07843E
- Deep Green: #064E3B
- Mint Green: #DCFCE7
- Background: #F8FAFC
- Card Surface: #FFFFFF
- Primary Text: #0F172A

Typography:

- Inter
- Plus Jakarta Sans where appropriate

Design requirements:

- Professional desktop marketplace layout.
- Consistent navigation bar across user modes.
- Animated Rent Products / List Products switch.
- Owner dashboard with sidebar navigation.
- Professional administrator dashboard.
- High-quality equipment images.
- Responsive desktop, tablet and mobile layouts.
- Reusable UI components.
- Animated page transitions.
- Animated homepage hero.
- Interactive category cards.
- Equipment card hover animations.
- Wishlist micro-interactions.
- Search autocomplete.
- Animated filter panels.
- Product image carousels.
- Availability calendars.
- Animated booking progress indicators.
- Payment confirmation animations.
- Animated dashboard charts and counters.
- Skeleton loading states.
- Toast notifications.
- AI chatbot typing and streaming effects.
- Accessible keyboard navigation.
- Reduced-motion accessibility support.

The actual interface shall not display fabricated
business statistics or misleading verification claims.

## 17. Technology Stack

Frontend:

- React.js
- JavaScript
- HTML5
- CSS3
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

Backend:

- Java 25
- Spring Boot 4.1.3
- Spring Framework
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate
- JDBC
- REST APIs
- JWT
- BCrypt
- OAuth 2.0
- Jakarta Validation
- Spring WebSocket
- STOMP
- Spring Mail
- Spring Scheduling
- Spring Boot Actuator
- Maven

Database and Storage:

- MySQL
- SQL
- Flyway
- Qdrant
- AWS S3

Artificial Intelligence:

- Spring AI
- Gemini API
- OpenAI API
- LLMs
- RAG
- Embeddings
- Vector Search
- AI Agents
- Prompt Engineering
- Tool Calling

Payments:

- Razorpay Test Mode
- Razorpay REST API or Java SDK
- Razorpay Checkout
- Webhooks
- HMAC SHA-256
- BigDecimal
- Idempotency

Testing:

- JUnit
- Mockito
- MockMvc
- Spring Boot Test
- Testcontainers
- Vitest
- React Testing Library
- Playwright
- Thunder Client / Postman
- Test-Driven Development

Cloud and DevOps:

- Git
- GitHub
- Docker
- Docker Compose
- GitHub Actions
- CI/CD
- AWS EC2
- AWS RDS
- AWS S3
- AWS IAM
- AWS CloudWatch
- Nginx
- HTTPS

Documentation:

- Markdown
- Swagger / OpenAPI
- Architecture diagrams
- ER diagrams
- Workflow diagrams
- README

Technology versions and compatibility shall be verified
during implementation.

## 18. Non-Functional Requirements

- Modular monolithic backend architecture.
- Separation of application responsibilities.
- Reusable and maintainable code.
- Consistent API response and error conventions.
- Secure authentication and authorization.
- Transactional database operations.
- Accurate monetary calculations.
- Database indexing and pagination.
- Optimized image loading.
- Responsive and accessible user interface.
- Secure configuration management.
- Automated regression testing.
- Application logging and monitoring.
- Repeatable local development setup.
- Containerized deployment.

## 19. Development Methodology

Each major feature shall follow:

1. Requirement analysis.
2. Technical design.
3. Write failing tests where applicable.
4. Implement functionality.
5. Verify passing tests.
6. Refactor code.
7. Perform integration and manual testing.
8. Update documentation.
9. Commit changes to Git.
10. Push verified changes to GitHub.

The original main branch shall remain preserved until
the upgraded application is verified.

## 20. Proposed Business Rules

The following implementation defaults require review
during detailed workflow design:

- Rental pricing uses inclusive calendar-day counting.
- Owner approval is required before payment.
- Approved bookings receive a limited payment window.
- Expired unpaid bookings release reserved inventory.
- Self-pickup is the initial handover method.
- Owner delivery can be added as an enhancement.
- Cancellation before handover follows a documented
  refund policy.
- Damage and deposit disputes require administrator review.
- Listings can publish immediately, subject to moderation.

Exact time limits, cancellation charges, extension rules
and dispute procedures shall be finalized before coding
the corresponding modules.

## 21. Out of Scope

- Real-money payment collection.
- Actual bank withdrawals and payouts.
- Aadhaar, PAN or government identity verification.
- Facial recognition.
- Real insurance integration.
- Native Android and iOS applications.
- Unnecessary microservices architecture.

Paid cloud services and AI API usage require separate
cost approval.

## 22. Final Project Deliverables

- Working Spring Boot backend.
- Responsive and animated React frontend.
- MySQL database schema and migrations.
- 480 demonstration equipment listings.
- Secure authentication system.
- Complete rental booking workflow.
- Test payment and simulated settlement system.
- Owner, renter and administrator interfaces.
- AI-powered equipment and rental assistance.
- Automated backend and frontend tests.
- Docker configuration.
- CI/CD workflows.
- Cloud deployment if approved and feasible.
- API documentation.
- Architecture and database diagrams.
- Professional GitHub README.
- Actual application screenshots.
- Demonstration credentials.
- Verified test results.
- Resume-ready project description.

All requirements above describe the planned application.
Features shall only be marked completed after implementation
and successful verification.
