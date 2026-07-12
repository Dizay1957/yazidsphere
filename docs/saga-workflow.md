# Order saga workflow

The current checkout path is synchronous and demo-grade:

```mermaid
sequenceDiagram
  Browser->>Gateway: POST /api/v1/orders
  Gateway->>Order: Forward request
  Order-->>Gateway: CONFIRMED in-memory order
  Gateway-->>Browser: Order confirmation
```

The intended production-style saga is documented below but not yet implemented:

```mermaid
sequenceDiagram
  Order->>Kafka: OrderCreated
  Kafka->>Inventory: reserve stock
  Inventory->>Kafka: InventoryReserved / InventoryReservationFailed
  Kafka->>Payment: authorize payment
  Payment->>Kafka: PaymentSucceeded / PaymentFailed
  Kafka->>Inventory: confirm or release stock
  Kafka->>Notification: customer outcome
```

Before implementing this flow, add durable order storage, idempotency keys, outbox/inbox tables, retry policy, and integration tests.
