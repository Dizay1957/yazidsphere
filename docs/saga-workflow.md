# Order saga

```mermaid
sequenceDiagram
  Order->>Kafka: OrderCreated
  Kafka->>Inventory: reserve
  Inventory->>Kafka: InventoryReserved
  Kafka->>Payment: process safe mock token
  Payment->>Kafka: PaymentSucceeded / PaymentFailed
  Kafka->>Inventory: confirm / release
  Kafka->>Notification: customer outcome
```
