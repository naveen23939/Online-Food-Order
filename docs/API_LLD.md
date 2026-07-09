# API Low-Level Design — Online Food Order Processing System

## 1. Order Service (`localhost:8081`) — public REST entry point

### POST /api/orders
Creates a new order (status `PLACED`), persists it, publishes an `order.created`
event to ActiveMQ, and returns immediately (the workflow runs asynchronously).

**Request**
```json
{
  "customerName": "Naveenkumar",
  "item": "Chicken Biryani",
  "amount": 249.00
}
```

**Response `201 Created`**
```json
{
  "id": 1,
  "customerName": "Naveenkumar",
  "item": "Chicken Biryani",
  "amount": 249.00,
  "status": "PLACED",
  "createdAt": "2026-07-02T10:15:30",
  "updatedAt": "2026-07-02T10:15:30"
}
```

**Errors**
- `400 Bad Request` — validation failure (blank fields, amount <= 0)

### GET /api/orders
Returns all orders with their current status. Polled by the React dashboard
every 2 seconds.

**Response `200 OK`**
```json
[
  { "id": 2, "customerName": "Divya", "item": "Masala Dosa", "amount": 120.00, "status": "KITCHEN_PREP", ... },
  { "id": 1, "customerName": "Naveenkumar", "item": "Chicken Biryani", "amount": 249.00, "status": "DELIVERED", ... }
]
```

### GET /api/orders/{id}
Returns a single order's detail.

**Errors**
- `404 Not Found` — order id does not exist

---

## 2. Payment Service (`localhost:8082`) — internal, called by Camunda

### POST /api/payment/process
Invoked by the Order Service's `PaymentDelegate` (Camunda service task).
Mocks a success/failure outcome (10% simulated failure rate) and persists
a payment record.

**Request**
```json
{ "orderId": 1, "amount": 249.00 }
```

**Response `200 OK`**
```json
{ "orderId": 1, "status": "SUCCESS", "transactionRef": "TXN-A1B2C3D4" }
```

---

## 3. Kitchen Service (`localhost:8083`) — internal, called by Camunda

### POST /api/kitchen/prepare
Invoked only when payment succeeds. Simulates food preparation and saves
a kitchen ticket.

**Request**
```json
{ "orderId": 1, "item": "Chicken Biryani" }
```

**Response `200 OK`**
```json
{ "orderId": 1, "status": "READY", "prepTimeSecs": 95 }
```

---

## 4. Delivery Service (`localhost:8084`) — internal, called by Camunda

### POST /api/delivery/deliver
Assigns a mock driver and marks the order delivered.

**Request**
```json
{ "orderId": 1 }
```

**Response `200 OK`**
```json
{ "orderId": 1, "driverName": "Arun", "status": "DELIVERED" }
```

---

## 5. ActiveMQ Queue Message Format

**Queue:** `order.created`
**Publisher:** Order Service (on order creation)
**Consumer:** Order Service itself (`OrderConsumer`), which starts the
Camunda `orderProcess` instance — this decouples the REST call from
workflow start-up per the async requirement.

```json
{
  "orderId": 1,
  "customerName": "Naveenkumar",
  "item": "Chicken Biryani",
  "amount": 249.00
}
```

---

## 6. Error Handling & Edge Cases

| Scenario | Handling |
|---|---|
| Invalid order payload | `400` with field-level validation messages (Bean Validation) |
| Order not found | `404` via `ResponseStatusException` |
| Payment fails | Camunda exclusive gateway routes to `Task_MarkCancelled`; order status becomes `CANCELLED`; workflow ends cleanly (no exception) |
| Downstream service (Payment/Kitchen/Delivery) unreachable | Delegate catches the `RestClientException`, logs it, and — for Payment — treats it as `paymentSuccess=false` so the order is safely cancelled instead of stuck |
| ActiveMQ broker down | Order is still saved with status `PLACED`; the publish call will throw, which should be surfaced to the caller as `500` (add a try/catch + retry/DLQ in a production hardening pass) |
| Duplicate polling load | `GET /api/orders` is a simple read; no side effects, safe to poll every 2s |

---

## 7. Camunda Process Variables

| Variable | Type | Set by | Used by |
|---|---|---|---|
| `orderId` | Long | OrderConsumer (start) | all delegates |
| `customerName`, `item`, `amount` | String/Double | OrderConsumer (start) | Kitchen/Payment delegates |
| `paymentSuccess` | Boolean | PaymentDelegate | Gateway_PaymentResult, OrderStatusDelegate |
