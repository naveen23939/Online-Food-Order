# DineOnTime — Frontend Blueprint

This document is the map for continuing frontend work in Antigravity IDE.
The app is already built and passes a clean production build
(`npm run build`, zero errors/warnings) — this is the reference to keep
new work consistent with.

## 1. Design system

**Concept**: Mumbai's dabbawala tiffin-delivery precision. Every visual
decision ties back to the tiffin carrier — warm, stacked, exact, on time.

**Palette** (`src/styles/tokens.css`):
| Token | Hex | Use |
|---|---|---|
| `--color-steel` | `#EDEFEC` | page background |
| `--color-cream` | `#FBF6EA` | cards, surfaces |
| `--color-ink` | `#241C15` | primary text, dark hero sections |
| `--color-turmeric` | `#E3A11F` | primary actions, brand accent |
| `--color-chili` | `#C1442E` | destructive actions, cancelled state |
| `--color-curry` | `#4C6B3E` | success, delivered state |

**Type**: `Fraunces` (display/headings) + `Inter` (body) + `JetBrains Mono`
(prices, order IDs — receipt-style numerals). Loaded via Google Fonts in
`public/index.html`.

**Signature element**: `TiffinTracker` (`src/components/common/TiffinTracker.js`)
— a 4-tier tiffin-carrier illustration that fills tier-by-tier as an order
progresses, replacing a generic progress bar. Used on both the order
detail page and the orders list. Turns chili-red if cancelled.

**Component conventions**:
- Global primitives (`.btn`, `.card`, `.field`, `.badge`, `.toast`) live in
  `tokens.css` — reuse them instead of writing new button/card CSS per page.
- Every page's CSS is co-located next to its `.js` file.
- No CSS framework — plain CSS with the token system above, per your
  "HTML, CSS, JavaScript with React" requirement.

## 2. Folder structure

```
frontend/src/
  api/              one file per backend domain (authApi, restaurantApi, foodApi, orderApi, paymentApi)
                    all requests go through http.js, which points at the
                    Gateway (localhost:8080) and auto-attaches the JWT
  context/
    AuthContext.js  login/register/logout + persisted user in localStorage
  components/
    layout/         NavBar (role-aware), ProtectedRoute (auth + role gate)
    common/         TiffinTracker, Toast, EmptyState, statusMeta.js
  pages/
    auth/           Login, Register (role toggle: Customer / Restaurant Owner)
    customer/       Discover, RestaurantDetail, Checkout, MyOrders
    owner/          OwnerDashboard, MenuManager, + 2 modal forms
  styles/tokens.css  the whole design system in one file
```

## 3. Routing map (`src/App.js`)

| Route | Page | Guard |
|---|---|---|
| `/login`, `/register` | Auth | public |
| `/` | Discover (search + nearby restaurants) | CUSTOMER |
| `/restaurants/:id` | Restaurant detail + menu + order | CUSTOMER |
| `/checkout/:id` | Order detail, Tiffin Tracker, Razorpay pay | CUSTOMER |
| `/orders` | Order history list | CUSTOMER |
| `/owner` | My Restaurants + create | RESTAURANT_OWNER |
| `/owner/restaurants/:id/menu` | Menu CRUD | RESTAURANT_OWNER |

`ProtectedRoute` redirects a role mismatch to *that user's own home*
(`/owner` or `/`), not always `/` — avoids a redirect loop for owners.

## 4. How each screen maps to the backend

| Screen | Calls (via Gateway :8080) | Backing service |
|---|---|---|
| Register/Login | `POST /api/auth/register`, `/login` | user-service |
| Discover — search | `GET /api/food/search?name&lat&lng` | food-discovery-service → restaurant-service |
| Discover — nearby | `GET /api/food/nearby?lat&lng&radius` | food-discovery-service → restaurant-service |
| Restaurant detail | `GET /api/food/restaurants/{id}` | food-discovery-service → restaurant-service |
| Place order | `POST /api/orders` | order-service (kicks off Kafka + Camunda) |
| Checkout — poll status | `GET /api/orders/{id}` (every 2s) | order-service |
| Checkout — pay | `GET /api/payments/config`, Razorpay Checkout.js, `POST /api/payments/confirm` | payment-service |
| My Orders | `GET /api/orders/my` | order-service |
| Owner — my restaurants | `GET /api/restaurants/my`, `POST /api/restaurants` | restaurant-service |
| Owner — menu CRUD | `POST/PUT/PATCH/DELETE /api/restaurants/.../menu...` | restaurant-service |

Every authenticated call carries `Authorization: Bearer <jwt>`
(`src/api/http.js`); the Gateway verifies it and forwards `X-User-Id` /
`X-User-Role` — no service below the Gateway re-implements JWT logic.

## 5. Known simplifications (intentional, flagged for you)

- **Single-item orders**: `Order` is `{item: String, amount: BigDecimal}`,
  matching the original take-home's contract. The UI supports quantity via
  a stepper that folds into the item string (`"2x Chicken Biryani"`) and
  multiplies the price — there's no multi-item cart/line-items table. If
  you want a real cart, that's a backend `Order` → `OrderItem[]` schema
  change, not just a frontend one.
- **No OTP registration** — single-step register/login, unlike DineOnTime's
  original OTP flow. Add an `EmailOtpService` + pending-registration table
  in `user-service` if you want it back.
- **Manual/geolocation-only location** — no address autocomplete or
  reverse geocoding; `Discover.js` uses `navigator.geolocation` with a
  hardcoded Chennai fallback.
- **Notification emails default off** (`notification.email-enabled: false`)
  — the Kafka consumer still logs every step, satisfying the take-home's
  console-log requirement, without requiring real SMTP creds to demo.

## 6. Before you touch it in Antigravity IDE

Run this once to confirm the baseline is clean, so any errors you see
later are from your own changes, not a starting-state issue:

```bash
cd frontend
npm install
npm run build     # should say "Compiled successfully." with 0 errors/warnings
npm start          # dev server at localhost:3000
```

Then bring the whole stack up per `README.md` (Zookeeper → Kafka →
Eureka → the 8 Spring Boot services → Gateway last) before testing any
screen end-to-end — most pages will show empty/loading states forever
if the Gateway can't reach a service yet.
