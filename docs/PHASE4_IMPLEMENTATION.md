# Phase 4 authentication and account-management update

**Baseline:** commit 658fe8fd32699718999b838522da5e2ddbeee091 (92 locally reported passing tests).
This update preserves registration and the JWT foundation. It is a candidate for the Phase 4 checkpoint, not a claim that the full new suite has passed. See the delivery verification report and run the full suite on your Windows / Java 25 / MySQL 8.0.46 environment before committing.

## Scope and design

- Existing V1 and V2 migrations are unchanged. V3 creates auth_sessions, refresh_tokens, verification_tokens and user_identities.
- User/profile persistence continues to use Spring Data JPA/Hibernate. Token records use parameterized Spring JDBC and row locks to make rotation and consumption atomic.
- Login: AuthenticationManager verifies BCrypt credentials. A session row and opaque 32-byte refresh token are created; only SHA-256 refresh hashes are stored. Access tokens contain sid, stable user ID, role and expiry. Every bearer-authenticated API request checks active session and current account/role in MySQL. Standalone JWTs without a session ID cannot authenticate.
- Refresh rotates on use. Replaying a used refresh token revokes its entire session family. Session lifetime is an absolute seven days; access tokens last 15 minutes by default. Logout revokes this session and all its refresh tokens. Password changes/resets revoke all sessions. Reuse the new refresh token immediately; concurrent refresh requests should be serialized by the future client.
- REST API is stateless and accepts explicit bearer tokens/JSON credentials; no cookie authentication. CSRF is disabled only inside the API chain. Optional OAuth navigation has a separate chain that retains CSRF and uses session-backed authorization state, OIDC nonce and PKCE. The session is invalidated after the OAuth flow. Do not change API authentication to cookies without revisiting CSRF.
- Google OAuth: provider subject maps to a local identity; only verified provider emails are accepted, existing local emails are not automatically linked. New Google account gets USER role and no local password. Callback redirects with opaque single-use 2-minute exchange code in a URL fragment, not JWT/refresh tokens. Provider tokens are not returned to client. Actual Google credentials must be configured separately.
- Email verification: 30-minute opaque token. Password reset: 15-minute opaque token; only email-verified active password accounts qualify. Phone verification: 5-minute six-digit OTP, 5 wrong attempts maximum, bound to the current number. New challenge invalidates previous one, 60-second resend cooldown. High-entropy tokens hashed using SHA-256. OTP hashes use a domain-separated HMAC key derived from JWT signing key to resist offline guessing of a database-only leak.
- Local demonstration delivery writes code/token messages under ignored .equiprent-demo/ in dev only (test inbox under target); no code is returned in API responses. No real email/SMS provider is configured. Local files contain sensitive expiring secrets; read only on your machine, do not share and delete after demo.
- Profile API: email immutable in this phase; name/phone/bio/city/locality editable. Omitted or null fields leave unchanged; empty strings clear optional fields. Phone changes reset verification and invalidate pending OTPs. Public profile excludes email, phone and password. Equipment/review lists belong to later modules. Avatar supports PNG/JPEG up to 2 MB, 2048×2048, re-encodes PNG with generated names under ignored .equiprent-avatars/. Local-file storage is for demo; old avatar files require periodic cleanup.
- In-memory fixed-window per-address auth rate limit (30 POSTs/minute including registration and refresh; password PATCH included). Does not trust client-provided forwarded headers. Disabled in test profile. Not a distributed production rate limiter; production needs gateway, per-account abuse controls and monitoring. Old expired/used tokens should eventually be purged; preserve revoked refresh hashes until family expiry for replay detection.
- Production needs HTTPS, secrets management, actual email/SMS delivery adapters, proxy/CORS policy, distributed abuse controls, avatar storage/cleanup, secret rotation and security review. Admin audit operations are deferred to Admin module. Google end-to-end must be tested with a real configured client. This is a portfolio demonstration.

## API contract (base URL /api/v1)

All JSON body endpoints use Content-Type application/json unless noted. For protected endpoints use Authorization: Bearer ACCESS_TOKEN. Never log/share tokens.

| Method | Path | Access / request | Success |
|---|---|---|---|
| POST | /auth/register | Existing registration contract | 201 |
| POST | /auth/login | Public; email, password | 200 SessionResponse |
| POST | /auth/refresh | Public; refreshToken | 200 SessionResponse (rotated) |
| POST | /auth/logout | Bearer; no body | 204 |
| GET | /users/me | Bearer | 200 private profile |
| PATCH | /users/me | Bearer; optional name, phone, bio, city, locality | 200 private profile |
| POST | /users/me/avatar | Bearer; multipart file field file | 200 private profile |
| GET | /users/avatars/{name} | Public generated PNG URL | 200 image/png |
| GET | /users/{id}/public-profile | Public, active account | 200 public profile |
| PATCH | /users/me/password | Bearer; currentPassword, newPassword | 204 (all sessions revoked) |
| POST | /auth/email/send-verification | Bearer; no body | 202 |
| POST | /auth/email/verify | Public; token | 204 |
| POST | /auth/phone/send-otp | Bearer; no body | 202 |
| POST | /auth/phone/verify-otp | Bearer; code (six-digit string) | 204 |
| POST | /auth/forgot-password | Public; email | 202 generic acknowledgement |
| POST | /auth/reset-password | Public; token, newPassword | 204 |
| POST | /auth/google/exchange | Public; token (single-use exchange code) | 200 SessionResponse |

SessionResponse fields: accessToken, refreshToken, tokenType ("Bearer"), expiresIn (seconds), userId, role. Token responses use no-store. Wrong login or invalid refresh/session returns 401; validation or invalid/expired verification challenge 400; duplicate contact 409; insufficient access 403; rate limit 429.

Google navigation outside /api/v1: GET /oauth2/authorization/google, callback /login/oauth2/code/google (Google redirect). Local demo /oauth2/demo displays the short-lived exchange code; future frontend may supply a fixed callback page.

## Local verification on your Windows setup

1. Stop Spring Boot. In PowerShell from C:\Projects\EquipRent\backend-spring:

       .\mvnw.cmd clean test

   Do not drop databases. The test database automatically migrates V3. Check actual count and failures. If successful, run:

       .\mvnw.cmd spring-boot:run

   to migrate development database.
2. Use Thunder Client with dummy credentials only. Register a unique test email (phase4-demo@example.test), name Demo User, password Demo-rental-test-password, optionally phone null; POST login with same email/password; save accessToken and refreshToken privately.
3. GET /users/me with Bearer accessToken, 200; without it, 401. Wrong login must return generic 401. PATCH /users/me with {"name":"Demo Updated","city":"Bengaluru","bio":"Equipment enthusiast"}; confirm public profile doesn't include contact information. POST avatar Body Form with multipart field file and a small PNG; open returned avatar path.
4. POST refresh with {"refreshToken":"CURRENT_REFRESH_TOKEN"}; replace both stored tokens. Reuse old refresh in controlled test to see 401 and family revocation; new access token is then rejected. Log in again and POST logout with Bearer token; both access and refresh now rejected.
5. After fresh login, POST email/send-verification. In backend-spring open the latest local inbox message:

       Get-ChildItem .equiprent-demo -File | Sort-Object LastWriteTime -Descending | Select-Object -First 1 | ForEach-Object { code -r $_.FullName }

   Copy token privately to POST email/verify with {"token":"LOCAL_TOKEN"}. GET me -> emailVerified true. Repeat verify -> 400.
6. PATCH me with a test-format phone not associated with another demo (no real SMS is sent); POST phone/send-otp. Read latest local file, POST phone/verify-otp with {"code":"123456"} using actual code as a string. GET me -> phoneVerified true. Changing or clearing phone resets verification.
7. PATCH password with {"currentPassword":"YOUR_DEMO_PASSWORD","newPassword":"New-demo-password-456"}; previous access and refresh stop working. Login new password. POST forgot-password with verified demo email; read newest local reset message, POST reset-password with {"token":"LOCAL_TOKEN","newPassword":"Another-demo-password-789"}. Login using new password. Unknown email yields same generic 202.
8. SQL checks without secret values:

       SELECT version,description,success FROM flyway_schema_history;
       SELECT id,user_id,expires_at,revoked_at FROM auth_sessions;
       SELECT user_id,CHAR_LENGTH(token_hash) AS hash_length,revoked_at FROM refresh_tokens;
       SELECT user_id,purpose,attempt_count,consumed_at FROM verification_tokens;

   Do not delete old tables or edit V1/V2.

## Google OAuth setup (optional; real provider verification required)

Use Google Cloud Console > Google Auth platform > Clients (official docs https://developers.google.com/identity/protocols/oauth2/web-server). Configure consent screen and add your own test user when required; create a Web application client. Authorized redirect URI must exactly be http://localhost:8080/login/oauth2/code/google.

In backend-spring, create/open ignored oauth-local.properties (never share these values):

    EQUIPRENT_GOOGLE_ENABLED=true
    EQUIPRENT_GOOGLE_CLIENT_ID=YOUR_CLIENT_ID
    EQUIPRENT_GOOGLE_CLIENT_SECRET=YOUR_CLIENT_SECRET
    EQUIPRENT_GOOGLE_CALLBACK=http://localhost:8080/oauth2/demo

Restart server, open http://localhost:8080/oauth2/authorization/google in browser and sign in with test user. Local callback displays a single-use exchange code. Immediately submit it as {"token":"CODE"} at POST /api/v1/auth/google/exchange. Response must contain application access and refresh tokens. Test GET me. An existing local registration email is intentionally rejected instead of linked silently; use a separate test Google account.

When not using Google, set EQUIPRENT_GOOGLE_ENABLED=false or omit file. Tests run with Google disabled. The real OAuth round-trip is not verified by unit tests.

## Phase 4 exit condition

Full Maven suite passes with Java 25 / MySQL, manual login-refresh-logout/account checks pass, Google end-to-end verified using your own configured client if claiming Google sign-in completed. Commit changes only after review, never stage local files. Resume: claim only actually exercised implementations and describe OTP/email as demonstration-mode where applicable.
