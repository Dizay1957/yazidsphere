# YazidSphere

YazidSphere is a production-style Java 21 commerce platform built as independently deployable Spring Boot services. It pairs an editorial, responsive storefront with an API gateway, product catalogue, cart, inventory, order, mock payment, customer, and notification boundaries.

The storefront is served by the gateway and includes product imagery, filtering, product detail modals, cart persistence, checkout confirmation, shipping/returns, product care, contact, and responsive mobile layouts.

## Quick start

```bash
mvn -DskipTests package
docker compose up -d --build
```

Open the storefront at **http://localhost:8088**.

Port 8088 is used on the host to avoid common conflicts with locally installed web servers; the gateway still listens on port 8080 inside Docker. Keycloak is at http://localhost:8090, MailHog at http://localhost:8025, Prometheus at http://localhost:9090, and Grafana at http://localhost:3000.

## Smoke test

```powershell
Invoke-WebRequest http://localhost:8088/actuator/health
Invoke-WebRequest http://localhost:8088/
Invoke-WebRequest http://localhost:8088/api/v1/products?size=100
Invoke-WebRequest http://localhost:8088/images/products/arc-table-lamp.png
```

Checkout is intentionally safe and uses a mock order/payment flow. Use the storefront "Secure checkout" button after adding a product to the bag. Successful orders return a generated order number and `CONFIRMED` status.

## Architecture

```mermaid
flowchart LR
  Web[Editorial storefront] --> Gateway[API Gateway]
  Gateway --> Customer
  Gateway --> Product[(Product service)]
  Gateway --> Cart
  Gateway --> Order
  Gateway --> Inventory
  Gateway --> Payment
  Product --> PDB[(Product PostgreSQL)]
  Order -. domain events .-> Kafka
  Kafka -.-> Inventory
  Kafka -.-> Payment
  Kafka -.-> Notification
```

The shared `common-events` module contains only transport contracts. Business services do not share persistence models. Important workflow messages use a versioned envelope with event, correlation, causation, producer, and timestamp metadata.

## Services and ports

| Component | Port | Purpose |
|---|---:|---|
| API Gateway + storefront | 8088 | Public entry point and correlation IDs (container port 8080) |
| Customer | 8081 | Profiles boundary |
| Product | 8082 | PostgreSQL-backed seeded catalogue |
| Cart | 8083 | Active cart boundary |
| Inventory | 8084 | Stock boundary |
| Order | 8085 | Checkout and order history |
| Payment | 8086 | Safe mock tokens (`tok_success`, `tok_failure`, `tok_timeout`) |
| Notification | 8087 | Notification boundary |

## Storefront features

- Responsive editorial homepage
- Product catalogue with images and category filtering
- Product details modal
- Persistent cart in `localStorage`
- Secure-checkout simulation through the order service
- Order confirmation panel
- Shipping & returns, product care, contact, and story sections

## Local development

Run PostgreSQL from Compose, then start a service with `mvn -pl product-service spring-boot:run`. Actuator health is available at `/actuator/health`. Product schema and realistic seed data are managed by Flyway.

The product database uses the Compose volume `product-data-v2`. If you previously ran an older version and see PostgreSQL credential errors, recreate the stack with:

```bash
docker compose down
docker compose up -d --build
```

## Current limitations

The repository establishes a runnable distributed baseline and complete storefront checkout experience. Inventory, customer, cart, and notification currently expose their application/health boundary. Kafka consumers, transactional outboxes, Keycloak authorization policies, Redis persistence, full database ownership for every service, and Testcontainers suites are documented as the next implementation phase rather than represented as completed.

Never use the Compose development credentials in production. Replace them through environment variables and terminate TLS at the ingress.
