### **High-Level Focus**

- **Phase 1**: Lock app to travelers + basic security.
- **Phase 2**: Booking & payment integrity.
- **Phase 3**: Traveler UX & loyalty.
- **Phase 4**: Scale & performance.

---

### **Short, Actionable To‑Do List**

#### **1. Traveler-Only & Security Basics (Start Here)**

- **1.1 Lock bookings to the logged-in traveler**
  - Update `/bookings` GET so it **always requires a valid token** and only returns bookings for that user (remove `listAll` fallback).
- **1.2 Protect obviously admin/cron endpoints**
  - Restrict `/currency/update` (and any similar admin-style routes) to **server-only access** (secret key or IP allowlist), not the mobile app.
- **1.3 Fix JWT and error handling**
  - Enforce **non-default `JWT_SECRET`** and fail hard if missing.
  - Change the global error handler to **return a generic 500 message** to clients and log full stack traces only on the server.

#### **2. Booking & Payment Safety**

- **2.1 Trust server prices, not the app**
  - On `POST /bookings`, **recalculate total price on the server** using flight + cabin data, ignore client totals.
- **2.2 Harden payment flows**
  - On `/payments/initiate`, validate that **amount matches booking total** and booking is in `pending` state.
  - Add **signature/HMAC verification** for all payment callbacks (M-Pesa, DPO, Onafriq; Paystack already done).
  - Make **payment status update + ticket sending idempotent** (no double tickets on repeated callbacks).

#### **3. Traveler UX & Trust**

- **3.1 Decide guest vs forced login (one decision)**
  - Pick either:
    - **Guest booking allowed** + “create account after booking”, or  
    - **Login required** but with **minimal registration**.
- **3.2 Clean core booking journey**
  - Walk through: **Search → Results → Passenger Details → Checkout → Payment → Ticket** and remove any extra steps / duplicate fields.
- **3.3 Show pricing + loyalty clearly**
  - Add **price breakdown** (base fare + taxes/fees) at checkout and in confirmation.
  - Show **current tier + points** and **“You will earn X points”** on checkout.

#### **4. Scale & Performance (After Above)**

- **4.1 Quick wins**
  - Cache on server (and then app) for: **`/destinations`, `/cabin-classes`, `/home-content`, `/currency/rates`**.
  - Add indices for: `bookings(user_id, created_at)`, `notifications(user_id, is_read, created_at)`, `flights(origin_id, destination_id, departure_date)`.

---

If you tell me which **single item** you want to do next (e.g. “lock bookings to logged-in traveler” or “protect `/currency/update`”), I’ll walk you through the exact code changes step-by-step.