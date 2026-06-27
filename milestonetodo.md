## **Overall Structure**

You’ll work in **milestones**, each broken into **small, sequential tasks** you can tackle one by one.  
Order is already prioritized for **traveler safety + trust first**, then UX, then scale.

---

### **Milestone 1 – Traveler-Only & Security Baseline**

**1.1 Clarify and lock roles (Traveler only)**  
1. **Inventory endpoints**: List all current routes and mark which are “traveler-only” vs “admin-like”.  
2. **Remove public `listAll`**: Change `/bookings` so it **always requires auth** and only returns bookings for the token’s `user_id`.  
3. **Protect cron/admin endpoints**:  
   - Restrict `/currency/update` and similar to **server-only access** (secret key or IP allowlist).  
   - Decide if any “admin-ish” routes should be removed from this public API entirely.

**1.2 Harden auth & tokens**  
4. **Enforce non-default `JWT_SECRET`**:  
   - Fail fast on startup if `JWT_SECRET` is missing or equals `'default_secret'`.  
5. **Shorten token life**: Reduce JWT `exp` to **24–72 hours**.  
6. **Add logout on server**: Implement a simple **token version or blacklist** per user so logout can invalidate active tokens.  
7. **Standardize auth helper**: Create a **single auth middleware/helper** used by all controllers instead of duplicating token parsing.

**1.3 Make errors traveler-safe**  
8. **Change fatal error handler**:  
   - Return only generic `"Internal server error"` to client.  
   - Log stack traces to file/log system only.  
9. **Normalize JSON responses**: Ensure **all controllers** use `Response::json` and never echo raw JSON.

**1.4 Mobile security basics**  
10. **Disable full-body HTTP logging in release**:  
    - Configure `HttpLoggingInterceptor` to `NONE` in release builds.  
11. **Externalize BASE_URL**: Move API base URL to **build config/flavors** instead of hard-coded constant.

---

### **Milestone 2 – Booking & Payment Integrity (Traveler Safety)**

**2.1 Server-side pricing integrity**  
12. **Recompute booking totals on server**:  
    - On `POST /bookings`, ignore raw client totals and **recalculate** from flight + cabin data.  
13. **Validate amounts on payment initiate**:  
    - On `/payments/initiate`, verify the **amount matches the booking total** and status is `pending`.  

**2.2 Secure webhooks & idempotency**  
14. **Add signature checks**:  
    - Implement HMAC or provider-specific verification for **M-Pesa, DPO, Onafriq** callbacks (Paystack already has it).  
15. **Centralize payment update logic**:  
    - One function to update `payment_status` and trigger follow-up (ticket, loyalty), called by all gateways.  
16. **Add idempotency**:  
    - Ensure multiple callbacks for the same transaction **don’t re-issue tickets** or double-award loyalty.

**2.3 Clean payment states for travelers**  
17. **Normalize statuses**: Define canonical states: `pending`, `processing`, `paid`, `failed`, `cancelled`.  
18. **Map each gateway result → canonical state** and store consistently in DB.  
19. **Expose clean status to app**:  
    - Ensure API responses for payment status endpoints always use this canonical set.

---

### **Milestone 3 – Traveler-First UX Flows**

**3.1 Decide guest vs forced login**  
20. **Choose model**:  
    - Option A: **Guest search + guest booking**, signup after booking.  
    - Option B: Login required, but **very minimal registration** first.  
21. **Align backend**: Ensure guest booking path and account-linking (`/bookings/find`) are consistent with that decision.

**3.2 Smooth core journeys**  
22. **Search → Results → Passenger → Checkout → Payment → Ticket**:  
    - Review each screen to minimize steps and redundant fields.  
23. **My Trips & Check-in**:  
    - Ensure upcoming trips are prominent; check-in entry point is obvious.  
24. **Ticket view**:  
    - Confirm that after `paid` state, app navigates reliably to **TicketScreen** and can be re-opened from “My Trips”.

**3.3 Trust & clarity in-app**  
25. **Pricing breakdown**: Add base fare + taxes/fees breakdown at checkout and in confirmation.  
26. **Privacy / security screen**:  
    - Simple page in Profile explaining data use and how to contact support.  
27. **Payment messages**:  
    - For each state (`pending`, `failed`, etc.), define and implement **clear user-facing messages and CTAs** (retry, go to My Trips, contact support).

**3.4 Loyalty visibility**  
28. **Show current tier + points on Home/Profile**.  
29. **Show “You’ll earn X points” on checkout**.  
30. **Show points earned per trip** in “My Trips” detail.

---

### **Milestone 4 – Architecture, Performance & Caching**

**4.1 Modularize the monolith (by traveler domains)**  
31. **Define domain modules**: Auth/Profile, Booking, Payments, Loyalty, Notifications, Content.  
32. **Introduce service layer**:  
    - `BookingService`, `PaymentService`, etc., moving orchestration out of controllers.  
33. **Introduce a small router/dispatcher** instead of the `if` chain in `index.php`.  

**4.2 Async processing for non-UX-critical work**  
34. **Introduce job queue abstraction** (even if first version is a DB table + cron).  
35. **Move to jobs**:  
    - Ticket email sending.  
    - Loyalty point awarding.  
    - Notification sends.  
36. **Implement booking TTL job**:  
    - Cancel/unlock unpaid bookings after configured time.

**4.3 Caching & DB performance**  
37. **Backend caching** (Redis/Memcached):  
    - `/destinations`, `/cabin-classes`, `/home-content`, `/currency/rates`.  
38. **Client caching**:  
    - Cache the same data in the app and define refresh rules.  
39. **Add key indexes** on bookings, notifications, flights, and transactions as per main queries.  
40. **Integrate health checks with LB** and confirm readiness for multiple PHP instances.

---

### **Milestone 5 – Analytics, Growth, and Polish**

**5.1 Observability & monitoring**  
41. **Define metrics & logs**: errors, booking conversions, payment success rates, webhook failures.  
42. **Set up dashboards + alerts** for core KPIs and failure conditions.

**5.2 Growth & retention**  
43. **Add event tracking** in the app for funnel steps (search, add passengers, reach payment, complete booking).  
44. **Promo codes**: Wire promo codes into checkout and backend validation.  
45. **Basic campaigns**:  
    - Notification templates for reminders and “book again” nudges.

---

If you tell me where you want to start (e.g., “Milestone 1, task 1”), I can help you implement that specific item step-by-step (code changes, schema updates, and tests) before moving to the next.

---

#### Milestone 1 – Task 1: Endpoint Inventory (Traveler vs Admin/Internal)

| Path / Pattern                           | Method(s)               | Description                                      | Category              | Notes / Actions                                                                 |
|-----------------------------------------|-------------------------|--------------------------------------------------|-----------------------|---------------------------------------------------------------------------------|
| `/`                                     | GET                     | API root ping                                    | Infra (public-safe)   | OK as simple ping; no change needed.                                            |
| `/health`                               | GET                     | Health check                                     | Infra / Internal      | Prefer for LB/monitoring; consider IP allowlist if exposed publicly.           |
| `/auth/register`                        | POST                    | Traveler registration                            | Traveler              | Core traveler flow.                                                             |
| `/auth/login`                           | POST                    | Traveler login                                   | Traveler              | Core traveler flow.                                                             |
| `/auth/profile`                         | GET, PUT                | View / update traveler profile                   | Traveler              | Requires auth; keep.                                                            |
| `/auth/password`                        | PUT                     | Change password                                  | Traveler              | Requires auth; keep.                                                            |
| `/auth/device-token`*                   | POST                    | Register push device token                       | Traveler              | Requires auth; keep for notifications.                                          |
| `/auth/forgot-password`*                | POST                    | Request password reset code                      | Traveler              | Public but scoped by email; OK.                                                 |
| `/auth/reset-password`*                 | POST                    | Reset password using code                        | Traveler              | Public but scoped by email+code; OK.                                            |
| `/auth/delete-account`*                 | DELETE                  | Delete traveler account                          | Traveler              | Requires auth; consider soft-delete instead of hard delete.                    |
| `/auth/profile-photo`*                  | POST                    | Upload traveler profile photo                    | Traveler              | Requires auth; relies on Cloudinary; keep.                                      |
| `/flights/search`                       | GET                     | Search flights                                   | Traveler              | Core search.                                                                    |
| `/flights/status`                       | GET                     | Flight status search                             | Traveler              | Traveler-facing.                                                                |
| `/flights/{id}`                         | GET                     | Flight details by ID                             | Traveler              | Traveler-facing; ensure no sensitive inventory data.                            |
| `/cabin-classes`                        | GET                     | List cabin classes                               | Traveler              | Used in booking flows.                                                          |
| `/bookings`                             | POST                    | Create booking (guest or logged-in)              | Traveler              | Core traveler booking.                                                          |
| `/bookings`                             | GET                     | List bookings                                    | **Mixed / Risky**     | Today: with token or `user_id` → `listByUser`, else `listAll` (admin-like).    |
| `/bookings/{REFERENCE}`                 | GET                     | Get booking by reference                         | Traveler              | Used for details/linking; ensure name/ownership checks in controller.          |
| `/bookings/find`                        | POST                    | Link existing booking to traveler account        | Traveler              | Requires auth; traveler-facing.                                                 |
| `/bookings/update_payment`              | POST                    | Update booking payment status                    | Internal / Payment    | Should be **internal-only** (used by payment flows); not for traveler direct.  |
| `/payments/initiate`                    | POST                    | Start payment (generic, by method)               | Traveler              | Main traveler payment entrypoint (Android).                                     |
| `/payments/callback`                    | POST                    | Legacy generic payment callback                  | Internal              | Gateway/server callback only; should be locked down or deprecated.             |
| `/payments/paystack/initialize`         | POST                    | Initialize Paystack payment                      | Traveler / Web        | Traveler-facing for Paystack-specific flows (likely web/iOS).                  |
| `/payments/paystack/verify`             | GET                     | Verify Paystack payment                          | Internal/Admin        | Typically server-side/back-office; keep internal.                               |
| `/payments/paystack/webhook`            | POST                    | Paystack webhook                                 | Internal              | Provider-only; must require signature.                                          |
| `/payments/mpesa/initialize`            | POST                    | Initiate M-Pesa STK push                         | Traveler              | Traveler-facing.                                                                |
| `/payments/mpesa/callback`              | POST                    | M-Pesa callback                                  | Internal              | Provider-only; internal, must verify source.                                    |
| `/payments/mpesa/status`                | GET                     | Poll M-Pesa payment status                       | Traveler / Internal   | Used by app for polling; ensure auth + correct params.                          |
| `/payments/onafriq/initialize`          | POST                    | Initiate Onafriq mobile money                    | Traveler              | Traveler-facing.                                                                |
| `/payments/onafriq/callback`            | POST                    | Onafriq callback                                 | Internal              | Provider-only; internal, must verify source.                                    |
| `/payments/onafriq/status`              | GET                     | Poll Onafriq status                              | Traveler / Internal   | Traveler polling; ensure auth + canonical status mapping.                      |
| `/payments/dpo/initialize`              | POST                    | Initialize DPO card payment                      | Traveler              | Traveler-facing (cards).                                                        |
| `/payments/dpo/callback`                | GET                     | DPO callback / browser redirect                  | **Mixed / Risky**     | Provider + user redirect; must verify + handle safely.                          |
| `/payments/dpo/verify`                  | GET                     | Verify DPO transaction                           | Internal              | Should be server-side only.                                                     |
| `/checkin`                              | POST                    | Create check-in for booking                      | Traveler              | Requires auth; traveler-only.                                                   |
| `/checkin/{booking_id}`                 | GET                     | Get check-in details / boarding pass             | Traveler              | Requires auth; traveler-only.                                                   |
| `/destinations`                         | GET                     | List/search destinations                         | Traveler              | Traveler-facing; candidate for caching.                                         |
| `/home-content`                         | GET                     | Home screen content (offers, hotels, experiences)| Traveler              | Traveler-facing; candidate for caching.                                         |
| `/currency/rates`                       | GET                     | Cached FX rates for app                          | Traveler              | Traveler-facing; read-only.                                                     |
| `/currency/update`                      | ANY                     | Refresh FX from Fixer.io                         | **Admin/Internal**    | Cron/admin-only; must not be exposed to travelers.                              |
| `/loyalty/info`                         | GET                     | Traveler loyalty tier/info                       | Traveler              | Requires auth; traveler-only.                                                   |
| `/loyalty/history`                      | GET                     | Traveler loyalty history                         | Traveler              | Requires auth; traveler-only.                                                   |
| `/notifications`                        | GET                     | Get traveler notifications                       | Traveler              | Requires auth; traveler-only.                                                   |
| `/notifications/unread-count`           | GET                     | Get unread notification count                    | Traveler              | Requires auth; traveler-only.                                                   |
| `/notifications/read/{id}`              | POST                    | Mark single notification as read                 | Traveler              | Requires auth; traveler-only.                                                   |
| `/notifications/read-all`               | POST                    | Mark all notifications as read                   | Traveler              | Requires auth; traveler-only.                                                   |
| `/notifications/{id}`                   | DELETE                  | Delete a notification                            | Traveler              | Requires auth; traveler-only.                                                   |

**Key findings for Milestone 1, Task 1**

- Traveler-only endpoints are clearly dominated by: `/auth/*`, `/flights*`, `/bookings` (except `listAll`), `/payments/*/initialize`, `/payments/initiate`, `/checkin*`, `/destinations`, `/home-content`, `/currency/rates`, `/loyalty/*`, `/notifications*`.  
- **Admin/Internal or risky mixed endpoints** to address in later tasks:  
  - `/bookings` GET fallback to `listAll` when no auth or `user_id`.  
  - `/currency/update` (cron/admin only).  
  - Payment verification and webhook endpoints: `/payments/*/callback`, `/payments/*/verify`, `/payments/callback`.  
  - `/bookings/update_payment` should be internal-only and not reachable directly from the traveler app.
