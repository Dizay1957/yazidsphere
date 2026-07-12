# Event catalog

`common-events` contains Java records for the intended commerce workflow contracts, but the running services do not publish or consume Kafka messages yet.

## Planned topics

- `customer-events`
- `order-events`
- `inventory-events`
- `payment-events`
- `notification-events`

## Planned event types

- `OrderCreated`
- `InventoryReserved`
- `InventoryReservationFailed`
- `PaymentSucceeded`
- `PaymentFailed`
- `OrderConfirmed`

## Contract guidance

Events should be wrapped in a versioned envelope containing:

- event ID
- event type
- correlation ID
- causation ID
- producer
- timestamp
- payload

Runtime producers/consumers, schema evolution tests, retry policy, and dead-letter topics are future work.
