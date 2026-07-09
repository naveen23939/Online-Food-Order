# Database Design — Online Food Order Processing System

Single shared MySQL database `food_order_db`. Each microservice owns and
writes to exactly one table, but all services can read across the schema
if needed (kept simple for the take-home; in a stricter setup each service
would get its own schema/database and the Order Service would expose an
internal read API instead).

## Tables

### `orders` (Order Service)
| Column | Type | Notes |
|---|---|---|
| id | BIGINT, PK, AUTO_INCREMENT | |
| customer_name | VARCHAR(120) | |
| item | VARCHAR(255) | |
| amount | DECIMAL(10,2) | |
| status | ENUM(PLACED, PAYMENT_PROCESSING, KITCHEN_PREP, OUT_FOR_DELIVERY, DELIVERED, CANCELLED) | default PLACED |
| process_instance_id | VARCHAR(64) | Camunda process instance id, nullable |
| created_at | TIMESTAMP | default now |
| updated_at | TIMESTAMP | on update now |

### `payments` (Payment Service)
| Column | Type | Notes |
|---|---|---|
| id | BIGINT, PK, AUTO_INCREMENT | |
| order_id | BIGINT, FK -> orders.id | |
| amount | DECIMAL(10,2) | |
| status | ENUM(SUCCESS, FAILED) | |
| transaction_ref | VARCHAR(64) | mock transaction id |
| created_at | TIMESTAMP | default now |

### `kitchen_tickets` (Kitchen Service)
| Column | Type | Notes |
|---|---|---|
| id | BIGINT, PK, AUTO_INCREMENT | |
| order_id | BIGINT, FK -> orders.id | |
| item | VARCHAR(255) | |
| status | ENUM(PREPARING, READY) | default PREPARING |
| prep_time_secs | INT | simulated prep duration |
| created_at | TIMESTAMP | default now |

### `deliveries` (Delivery Service)
| Column | Type | Notes |
|---|---|---|
| id | BIGINT, PK, AUTO_INCREMENT | |
| order_id | BIGINT, FK -> orders.id | |
| driver_name | VARCHAR(120) | mock driver assignment |
| status | ENUM(ASSIGNED, DELIVERED) | default ASSIGNED |
| created_at | TIMESTAMP | default now |
| delivered_at | TIMESTAMP | nullable |

## ER Diagram

```mermaid
erDiagram
    ORDERS ||--o{ PAYMENTS : has
    ORDERS ||--o{ KITCHEN_TICKETS : has
    ORDERS ||--o{ DELIVERIES : has

    ORDERS {
        bigint id PK
        varchar customer_name
        varchar item
        decimal amount
        enum status
        varchar process_instance_id
        timestamp created_at
        timestamp updated_at
    }

    PAYMENTS {
        bigint id PK
        bigint order_id FK
        decimal amount
        enum status
        varchar transaction_ref
        timestamp created_at
    }

    KITCHEN_TICKETS {
        bigint id PK
        bigint order_id FK
        varchar item
        enum status
        int prep_time_secs
        timestamp created_at
    }

    DELIVERIES {
        bigint id PK
        bigint order_id FK
        varchar driver_name
        enum status
        timestamp created_at
        timestamp delivered_at
    }
```

Relationships: one `orders` row maps to at most one `payments`, one
`kitchen_tickets` (only created on payment success), and one `deliveries`
row (only created after kitchen prep) — modeled as 1-to-many for
flexibility (e.g. future retry attempts), enforced with a foreign key on
`order_id` in each child table.

See `/sql/schema.sql` for the executable DDL.
