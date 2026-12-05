# SpendWise database model

SpendWise uses PostgreSQL with Spring Data JPA. IDs are generated UUIDs, timestamps use UTC `Instant`, and enum values are stored as strings so adding a value does not renumber stored data. Monetary values use `NUMERIC(19,4)` through Java `BigDecimal`; currency fields hold three-letter uppercase ISO 4217 codes such as `INR` and `USD`.

## Tables and ownership

| Entity | Table | Ownership and key relationships |
|---|---|---|
| `User` | `users` | Root owner for all personal records; email is unique. |
| `Category` | `categories` | Belongs to one user; category names are unique per user. |
| `Subscription` | `subscriptions` | Belongs to one user and one category owned by that same user. |
| `Reminder` | `reminders` | Belongs to one user and one subscription owned by that user; optional trial reference is owner-matched and expiration reminders are unique per trial/due date. |
| `Notification` | `notifications` | Belongs to one user; optional subscription must belong to that user; an optional reminder source is unique to prevent duplicate delivery. |
| `CancellationRecord` | `cancellation_records` | Belongs to one user and one subscription owned by that user. |
| `SubscriptionPaymentHistory` | `subscription_payment_history` | Belongs to one user and one subscription owned by that user. |
| `FreeTrial` | `free_trials` | Belongs to one user and one subscription owned by that user; at most one trial per subscription. |

`Subscription` stores the display name and provider separately, optional description, decimal amount and uppercase ISO currency, billing cycle, dates, renewal toggle, payment-method description, cancellation URL, notes, status, user ID, and owner-matched category ID.

Every entity inherits `id`, `created_at`, and `updated_at` from `AuditableEntity`. Foreign keys on user-scoped child records include the owner ID as part of the subscription/category reference, so PostgreSQL rejects a row that points to another user's category or subscription. The scalar owner/FK IDs write the columns while read-only JPA associations expose the related records; constructors expect referenced users/categories/subscriptions to have been persisted first. Repositories also provide user-scoped lookups; future services must use these methods and must never load a user-owned row by ID alone when handling a request.

Indexes cover user/status and renewal-date lookups, reminder due dates, unread notification lists, and payment/cancellation history. JPA mappings also declare the primary, unique, and foreign-key constraints.

## Enumerations

- `UserStatus`: `ACTIVE`, `DISABLED`
- `BillingCycle`: `WEEKLY`, `MONTHLY`, `QUARTERLY`, `YEARLY`
- `SubscriptionStatus`: `ACTIVE`, `PAUSED`, `CANCELLED`, `EXPIRED`
- `FreeTrialStatus`: `ACTIVE_TRIAL`, `CONVERTED`, `CANCELLED`, `EXPIRED`
- `ReminderChannel`: `EMAIL`, `PUSH`, `IN_APP`; `ReminderStatus`: `PENDING`, `SENT`, `DISMISSED`, `FAILED`
- `NotificationType`: `RENEWAL_REMINDER`, `PAYMENT_SUCCEEDED`, `PAYMENT_FAILED`, `SUBSCRIPTION_UPDATED`, `FREE_TRIAL_EXPIRING`, `SYSTEM`
- `CancellationStatus`: `REQUESTED`, `CONFIRMED`, `REJECTED`, `WITHDRAWN`
- `PaymentStatus`: `PENDING`, `SUCCEEDED`, `FAILED`, `REFUNDED`

## Local database setup

Create a PostgreSQL database:

```sql
CREATE DATABASE spendwise;
```

Configure credentials in the process environment; do not put real passwords in source-controlled files.

PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/spendwise"
$env:DB_USERNAME = "spendwise"
$env:DB_PASSWORD = "your-local-password"
$env:SPRING_PROFILES_ACTIVE = "local"
$env:SESSION_COOKIE_SECURE = "false"
$env:JPA_DDL_AUTO = "update"
cd backend
mvn spring-boot:run
```

The `local` profile disables Flyway and uses Hibernate `update` for local initialization. `DB_USERNAME` and `DB_PASSWORD` are required environment variables. The base session and CSRF cookie setting is secure by default; local HTTP development must explicitly set `SESSION_COOKIE_SECURE=false`.

## Deployment guidance

Hibernate schema update is for local development only. The production profile enables Flyway using the versioned SQL migrations in `src/main/resources/db/migration` and runs Hibernate schema validation. Do not use `create`, `create-drop`, or automatic update in a production environment.

The initial migration creates the current schema. If upgrading a database created from an earlier SpendWise schema, do not mark the initial migration as applied blindly: back up the data, compare the live schema with `V1__initial_schema.sql`, and add a forward-only migration for any renames or enum conversions before production rollout. Hibernate `update` will not reliably rename prior columns or convert stored enum values.

Database constraints validate that currency values have the uppercase three-letter form. Application-level validation should additionally verify a currency code against the supported ISO 4217 set before persistence.

Subscription create, update, and delete operations use the authenticated user's UUID as the owner. List filters include text search over name/provider, category, status, and allow-listed sort fields; pages are capped at 100 records. Category assignment is resolved with both category ID and user ID, and the composite database foreign key provides an additional ownership guard.

Authenticated `GET /api/dashboard` and `GET /api/analytics` aggregate subscriptions by currency. Active cycle fees normalize to monthly equivalents using weekly × 52 / 12, monthly × 1, quarterly / 3, and yearly / 12; annual projections multiply normalized monthly expenditure by 12. Upcoming renewal counts cover today through the next 30 days. Estimated savings are calculated from cancelled subscription fees at the same monthly equivalent. The six-month spending trend sums successful payment-history entries by their recorded currency and payment month. Responses retain currency boundaries; no exchange rates are assumed.

## Free trials, reminders, and notifications

`FreeTrial` records UTC start/end instants, whether payment details are on file, expected post-trial price, auto-renewal preference, conversion time, and lifecycle status. The expected price is interpreted in the linked subscription currency. A trial pauses its owned subscription; explicit conversion applies the expected price and activates that subscription. Explicit cancellation cancels it. Expiration marks the linked subscription expired. The auto-renewal flag is descriptive until the user explicitly converts; no trial converts automatically.

Two in-app expiration reminders are queued for three days before the end date and on the end date (only dates on/after trial start are queued). A database unique key on `(free_trial_id, due_at)` prevents duplicates. The scheduled dispatcher locks due pending reminders, creates one notification per reminder using a unique reminder source, and marks the reminder sent. `GET /api/trials` and the dashboard materialize expired status using the current UTC date; remaining days are clamped at zero for non-active trials.

The free-trial status vocabulary uses `ACTIVE_TRIAL`. If a database already contains free trials from an earlier schema version storing `ACTIVE`, migrate those enum values to `ACTIVE_TRIAL` before deploying; Hibernate schema update does not migrate stored enum values.

## Financial assistant

The optional assistant is stateless and adds no database tables. Both `/api/assistant/insights` and `/api/assistant/chat` resolve the owner from the authenticated principal, then use the existing owner-scoped dashboard, payment-history, subscription, and trial services. Currency selection is explicit; the assistant never aggregates across currencies. Potential matches and review suggestions are derived from active subscription rows, and are informational only.

The AI provider is called only from the backend using `AI_API_KEY`, `AI_ASSISTANT_ENABLED`, `AI_MODEL`, and `AI_API_ENDPOINT` environment configuration. Provider requests receive a bounded summary for the selected currency, without subscription IDs or free-form notes, and have a fixed timeout. No provider key is sent to the browser. Provider errors return deterministic responses derived from the same verified data. The assistant has no mutation tools or assistant-specific mutation endpoints; it cannot change or cancel a subscription.

## Authentication and profile

The `users` table stores a BCrypt password hash in `password_hash`; application responses use `UserProfileResponse` DTOs and never serialize the entity or hash. Email is normalized to lowercase and protected by a unique database constraint in addition to the pre-insert duplicate check. Profile updates do not permit email or password changes.

Spring Security uses an HTTP session (30-minute idle timeout), session-ID rotation on login, an `HttpOnly` `SPENDWISE_SESSION` cookie, and `SameSite=Lax`. The session and CSRF cookies use `Secure` by default; set `SESSION_COOKIE_SECURE=false` only for local HTTP development. CSRF is enabled for all unsafe methods. Browser clients first call `GET /api/auth/csrf`, then send the returned token in the `X-XSRF-TOKEN` header along with credentials. The CSRF cookie is intentionally readable by same-origin frontend code; it is not the authentication credential. CORS allows credentials only for the explicit configured origins.

Registration and login are the only unauthenticated write endpoints. Every other `/api/**` endpoint requires authentication. The current-user profile is resolved from the authenticated principal, never from a caller-provided user ID. Authentication integration tests use an isolated H2 database and verify registration, duplicate-email handling, login, profile access/update, logout, and unauthorized access.
