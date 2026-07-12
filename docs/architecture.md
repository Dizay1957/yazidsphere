# Architecture

YazidSphere is a distributed commerce demo centered on a Spring Cloud Gateway public edge and independently runnable Spring Boot service boundaries.

## Implemented today

- The gateway serves the static storefront and routes `/api/v1/**` requests.
- The product service owns the product catalogue database and Flyway seed data.
- The order service accepts checkout requests and returns confirmed in-memory demo orders.
- The payment service exposes a safe mock payment API.
- Customer, cart, inventory, and notification services are present as deployable Spring Boot boundaries with health endpoints.
- The gateway adds correlation IDs and exposes `/api/system/health` to summarize downstream service health.

## Provisioned but not yet wired

- Kafka is included in Docker Compose, and `common-events` defines event envelope records, but there are no runtime producers or consumers yet.
- Redis is included in Docker Compose but the cart flow currently uses browser `localStorage`.
- Keycloak is included for future OAuth/OIDC enforcement but the gateway routes are not secured yet.
- Prometheus and Grafana are included for local observability exploration.

## Runtime flow

```mermaid
sequenceDiagram
  participant B as Browser
  participant G as API Gateway
  participant P as Product service
  participant O as Order service

  B->>G: GET /
  G-->>B: Static storefront
  B->>G: GET /api/v1/products
  G->>P: Forward catalogue request
  P-->>G: Product page
  G-->>B: Product data
  B->>G: POST /api/v1/orders
  G->>O: Forward checkout request
  O-->>G: CONFIRMED demo order
  G-->>B: Order confirmation
```

## Next architecture phase

The natural next step is replacing the in-memory order path with a proper checkout saga:

1. Persist order as `PENDING`.
2. Publish `OrderCreated` through a transactional outbox.
3. Reserve inventory.
4. Authorize payment.
5. Publish notification events.
6. Mark order `CONFIRMED` or compensate failed steps.

That work should include integration tests, idempotency keys, durable service databases, and authenticated gateway routes.
