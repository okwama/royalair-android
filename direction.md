## Executive Direction

**Reframe**: Treat this as a **single-tenant, traveler-only app**. The API exists purely to serve **end travelers**, not airline staff or admins. Anything “admin-ish” should be either:  
- removed, or  
- moved behind **separate internal tools/endpoints** (not in the traveler app’s surface).

Below is a **concrete roadmap** (roughly 3–4 sprints) focused on:  
1) **Trust & safety for travelers**,  
2) **Smooth booking & payment experience**,  
3) **Scalable, maintainable platform**.

---

## Phase 1 – Trust, Security & Data Integrity (Sprint 1–2)

### 1.1 Lock the Platform to Travelers

- **Clarify roles**:
  - Keep only `traveler` role in JWTs for this app.
  - **Remove or hard-lock** any endpoints that expose broad data (e.g. `/bookings` → `listAll`) or admin-like actions.
- **Endpoints clean-up**:
  - `/bookings`:
    - Enforce **auth required**.
    - For this app, only expose **“my bookings”** (by token user_id); remove unauthenticated `listAll`.
  - `/currency/update`, any cron/admin actions:
    - Require **server-side auth** (signed key, IP allowlist) or move to a **separate internal admin script**, not part of public traveler API.

### 1.2 Traveler-Facing Security & Privacy

- **JWT & session**:
  - Enforce **non-default `JWT_SECRET`**; app should **fail to start** if missing.
  - Reduce token lifetime (e.g. 24–72h) + introduce **refresh token** (stored securely on server side / http-only cookie if used on web later).
  - Add **logout server-side**: blacklist or version tokens per user so “Log out from all devices” is possible.
- **Error handling**:
  - Replace current fatal error JSON (with file + line) with **generic traveler-safe messages**:
    - “Something went wrong. Please try again or contact support.”
  - Keep full details in **server logs only**.
- **Mobile logging**:
  - Disable `HttpLoggingInterceptor.Level.BODY` for **release** builds.
  - Only log **minimal metadata** (no auth headers or PII) in production.

### 1.3 Data Integrity for Bookings & Payments

- **Server-side price validation**:
  - On `POST /bookings`:
    - Ignore client total; **recompute fare from server-side flight & cabin data**.
  - On payment initiate/callback:
    - Verify **amount matches booking total**, booking is in an allowed state (`pending_payment`), and not already `paid`.
- **Webhook hardening**:
  - Add **signature verification** for DPO and Onafriq callbacks (like Paystack):
    - Shared secret + HMAC on body.
  - Implement **idempotency**:
    - One payment event can only move a booking `pending -> paid` once.
    - Ensure ticket issuance function is **idempotent**.

---

## Phase 2 – Traveler-First Product & UX (Sprint 2–3)

### 2.1 Flows Designed for Travelers (Not Airline Staff)

- **Core journeys** (and ensure they’re smooth from app):
  - Search → Flight Results → Passenger Details → Checkout → Payment → Ticket → My Trips.
  - Upcoming trip → Check-in → Boarding Pass.
  - Profile → Loyalty → Notifications → Settings.
- **Guest vs Logged-in**:
  - Decide:
    - Either **force login but smooth onboarding** (minimal fields + clear benefits: tickets stored, faster checkout, loyalty).
    - Or **allow guest booking** and after confirmation:
      - “Create an account to save this trip & earn points”.
  - Given your backend supports guest bookings, I’d **allow guest search + booking** and **nudge to sign up** post-booking.

### 2.2 Build Traveler Trust

- **Transparency in pricing**:
  - Show **fare breakdown** (base fare, taxes, fees) at checkout.
  - Ensure confirmation and ticket emails match exactly what the app showed.
- **Security & privacy messaging** (in-app):
  - Add screens in **Profile → Privacy/Security** explaining:
    - How data is used.
    - Where tickets and payments are processed.
    - Device/session management (when available).
- **Clear payment states**:
  - For M-Pesa, DPO, Onafriq, Paystack:
    - Standardize states: `pending`, `processing`, `paid`, `failed`.
    - App UI for each:
      - Pending: show spinner + “You can close this screen; we’ll notify you when payment is confirmed”.
      - Failed: actionable messaging + retry CTA.
      - Paid: instant transition to **Ticket**.

### 2.3 Loyalty & Repeat Use

- **Surface loyalty everywhere it matters**:
  - Home: show current tier + points summary.
  - Checkout: “You’ll earn X points on this trip”.
  - My Trips: show points earned per booking.
- **Engagement loop**:
  - Notifications service:
    - Flight reminders, check-in opens, gate/terminal changes (when supported).
    - Post-trip prompts: “Rate your trip”, “Book again for similar route”.

---

## Phase 3 – Scale, Reliability & Maintainability (Sprint 3–4)

### 3.1 Modular Monolith for Traveler Domains

- **Domain modules** (still one deployable, but clean boundaries):
  - `Auth & Profile` (traveler only).
  - `Booking & Check-in`.
  - `Payments` (with a single façade for all providers).
  - `Loyalty`.
  - `Notifications`.
  - `Content` (home screen, destinations, offers, hotels).
- **Refactor controllers**:
  - Add a lightweight router and **shared auth middleware**.
  - Extract **services**:
    - `BookingService`, `PaymentService`, `NotificationService`, `LoyaltyService`.
  - Keep controllers thin: request validation → call service → map to response.

### 3.2 Async Where Travelers Don’t Need Sync

- **Background jobs** (later may be separate service, for now cron/worker):
  - Ticket generation + email sending.
  - Loyalty point awarding.
  - Notification fan-out.
  - Booking TTL expiry (e.g., release seats if not paid in X minutes).
- **Pattern**:
  - On successful payment callback:
    - Mark booking `paid`.
    - Enqueue jobs `IssueTicket`, `AwardLoyalty`, `NotifyTraveler`.
  - Workers process queues with **idempotent handlers**.

### 3.3 Performance & Caching for Traveler Experience

- **Backend caching**:
  - Cache:
    - `/destinations`, `/cabin-classes`, `/home-content`, `/currency/rates`.
  - Short TTLs (e.g. 5–30 minutes) and invalidate on admin updates.
- **App-side caching**:
  - Cache same data locally (DataStore/Room) to avoid slow cold starts.
- **DB & infra**:
  - Add **indexes** for main traveler queries:
    - `bookings(user_id, created_at)`.
    - `notifications(user_id, is_read, created_at)`.
    - `flights(origin_id, destination_id, departure_date)`.
  - Put PHP behind **LB + health checks**; plan for **DB read replicas** for reporting/heavier reads.

---

## Phase 4 – Traveler-Centric Polish & Growth (Ongoing)

### 4.1 UX Refinements

- **Onboarding**:
  - Single screen: phone/email + password.
  - Show **3 clear benefits**: “Tickets stored, faster checkout, loyalty points”.
- **My Trips & Check-in**:
  - Emphasize **upcoming trips** at top; old trips archived but visible.
  - Streamline check-in to as few screens as possible, with clear seat + baggage summary.

### 4.2 Growth & Retention

- Add basic **analytics** (events): searches, bookings, drop-offs at payment, check-ins completed.
- Add **campaign hooks**:
  - Promo codes at checkout.
  - Deep-linked offers from notifications into specific flows (e.g., pre-filled search).

---

## How to Execute

- **Sprint 1**: Security & integrity (Phase 1.1–1.3), with small UX additions to communicate trust.  
- **Sprint 2**: Traveler-first flows (guest vs logged-in, checkout clarity, payment UX, loyalty surfacing).  
- **Sprint 3**: Modularization + caching + async jobs introduction.  
- **Sprint 4+**: Analytics, growth features, and any remaining “enterprise hygiene” (monitoring, alerting, playbooks).

If you tell me your preferred sprint length and team size, I can turn this into a **detailed backlog** with specific tickets and acceptance criteria for each phase.
