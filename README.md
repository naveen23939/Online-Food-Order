# DineOnTime — Online Food Order Processing System

Full microservices platform: customer + restaurant-owner React frontend,
10 Spring Boot services, Eureka service discovery, an API Gateway with
JWT auth, Kafka messaging, a Camunda BPMN order workflow, and Razorpay
payments.

## Architecture

```
                         React Frontend (localhost:3000)
                                    |
                                    v
                       API Gateway (8080) — JWT verified here,
                       forwards X-User-Id / X-User-Role downstream
                    /        |        |         |          |        \
                   v         v        v         v          v         v
        user-svc(8081) restaurant(8082) food-disc(8083) order(8084) payment(8085) notification(8088)
              |               |                                |         |
              |               '--- Feign ---'         order(8084) --Feign--> kitchen(8086), delivery(8087)
              |
        MySQL (per-service DB)         Kafka (order.created, payment.result, order.status-changed)
                                        Camunda embedded in order-service

        Eureka Server (8761) — every service above registers here
```

## Services

| Service | Port | Responsibility |
|---|---|---|
| eureka-server | 8761 | service registry |
| api-gateway | 8080 | single entry point, JWT validation, routing |
| user-service | 8081 | register/login, JWT issuance |
| restaurant-service | 8082 | restaurants + menus, nearby/geo search |
| food-discovery-service | 8083 | search by dish/restaurant (Feign → restaurant-service) |
| order-service | 8084 | order REST API + embedded Camunda workflow engine |
| payment-service | 8085 | Razorpay order creation + signature verification |
| kitchen-service | 8086 | mock food preparation |
| delivery-service | 8087 | mock driver assignment/delivery |
| notification-service | 8088 | Kafka consumer, emails/logs order status changes |

## Prerequisites

- Java 17+, Maven 3.9+
- MySQL 8 running locally
- Apache Kafka (bundles Zookeeper) — https://kafka.apache.org/downloads
- Node.js 18+, npm
- A free Razorpay **Test Mode** account (https://dashboard.razorpay.com) for `payment-service`'s `key-id`/`key-secret`

## 1. Database

Each service auto-creates its own database via `ddl-auto: update` — just
make sure MySQL is running with the credentials in each `application.yml`
(default `root`/`root`, change if yours differs).

## 2. Infrastructure — start in this order

```bash
# Terminal 1 — Zookeeper
cd kafka_2.13-x.x.x && bin/zookeeper-server-start.sh config/zookeeper.properties

# Terminal 2 — Kafka (after Zookeeper is up)
bin/kafka-server-start.sh config/server.properties
```

## 3. Backend services — start in this order

```bash
# Terminal 3 — Eureka (must be first)
cd eureka-server && mvn spring-boot:run
# confirm at http://localhost:8761 before continuing

# Terminals 4-9 — any order, but before order-service
cd user-service && mvn spring-boot:run
cd restaurant-service && mvn spring-boot:run
cd food-discovery-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run       # set your Razorpay test keys in application.yml first
cd kitchen-service && mvn spring-boot:run
cd delivery-service && mvn spring-boot:run

# Terminal 10 — Order Service (after payment/kitchen/delivery are registered)
cd order-service && mvn spring-boot:run

# Terminal 11 — Notification Service
cd notification-service && mvn spring-boot:run

# Terminal 12 — API Gateway (LAST — routes to everything above)
cd api-gateway && mvn spring-boot:run
```

Check `http://localhost:8761` — every service should show `UP` before
you trust the Gateway to route to it.

## 4. Frontend

```bash
cd frontend
npm install
npm start   # localhost:3000
```

See `docs/FRONTEND_BLUEPRINT.md` for the full design system, routing map,
and screen-to-API mapping.

## 5. Try it end-to-end

1. Register as a **Restaurant Owner**, create a restaurant, add a few dishes.
2. Register as a **Customer** (separate browser/incognito), search for a
   dish or browse nearby, open a restaurant, place an order.
3. On the order's checkout page, click **Pay Now** — the Razorpay test
   checkout opens (use Razorpay's test card `4111 1111 1111 1111`, any
   future expiry/CVV).
4. Watch the Tiffin Tracker fill in as the order moves through
   `AWAITING_PAYMENT → KITCHEN_PREP → OUT_FOR_DELIVERY → DELIVERED`.
5. Watch each service's terminal for the required log lines, e.g.
   `[OrderService] Order #1 - Status: PLACED, Workflow started`.

## Docs

- `docs/API_LLD.md` — original take-home API contracts (superseded in
  parts by the Gateway routes above, kept for the assessment deliverable)
- `docs/DATABASE_DESIGN.md` — original 4-table schema + ER diagram
- `docs/FRONTEND_BLUEPRINT.md` — design system, folder structure, routing,
  and backend mapping for continuing frontend work
- `sql/schema.sql` — original take-home's standalone schema (now
  superseded by each service's own auto-created database)
