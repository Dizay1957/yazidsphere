# YazidSphere

YazidSphere is a portfolio-grade Java 21 microservices commerce demo with a polished editorial storefront, Spring Cloud Gateway, Docker Compose infrastructure, a PostgreSQL-backed product catalogue, and a safe mock checkout flow.

The project is intentionally honest about what is implemented today versus what is provisioned for the next production-hardening phase. Kafka, Redis, Keycloak, MailHog, Prometheus, and Grafana are included in the local stack, while Kafka consumers, Redis caching, and enforced Keycloak authorization are documented as planned extensions.

## What works today

- Responsive storefront served by the gateway at `http://localhost:8088`
- Product catalogue API backed by PostgreSQL and Flyway seed data
- Product imagery, filtering, product modal, local cart, and checkout confirmation
- Gateway routing to service boundaries with correlation IDs
- Mock order/payment path that returns confirmed demo orders
- Actuator health endpoints for every service
- Gateway system-health summary at `/api/system/health`
- Docker Compose stack for services and supporting infrastructure
- GitHub Actions CI for Maven build, JavaScript syntax checking, and Docker image smoke builds

## Quick start

```bash
mvn -DskipTests package
docker compose up -d --build
```

Open:

- Storefront: http://localhost:8088
- Gateway health: http://localhost:8088/actuator/health
- System health summary: http://localhost:8088/api/system/health
- Keycloak dev console: http://localhost:8090
- MailHog: http://localhost:8025
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

## Smoke tests

```powershell
Invoke-WebRequest http://localhost:8088/
Invoke-WebRequest http://localhost:8088/actuator/health
Invoke-WebRequest http://localhost:8088/api/system/health
Invoke-WebRequest http://localhost:8088/api/v1/products?size=100
Invoke-WebRequest http://localhost:8088/images/products/arc-table-lamp.png
```

Checkout is a safe demo flow. Add a product to the bag, click **Secure checkout**, and the order service should return a generated order number with `CONFIRMED` status.

## Architecture

```mermaid
flowchart LR
  Browser[Editorial storefront] --> Gateway[API Gateway]
  Gateway --> Product[Product service]
  Gateway --> Order[Order service]
  Gateway --> Payment[Payment service]
  Gateway --> Customer[Customer service]
  Gateway --> Cart[Cart service]
  Gateway --> Inventory[Inventory service]
  Gateway --> Notification[Notification service]
  Product --> ProductDb[(Product PostgreSQL)]
  Gateway --> Health[System health summary]
  Kafka[(Kafka)] -. provisioned .- Order
  Redis[(Redis)] -. provisioned .- Cart
  Keycloak[(Keycloak)] -. provisioned .- Gateway
```

## Services

| Component | Host port | Purpose |
|---|---:|---|
| API Gateway + storefront | 8088 | Public entry point, static storefront, routing, correlation IDs |
| Customer service | 8081 | Customer boundary shell and health |
| Product service | 8082 | PostgreSQL-backed catalogue |
| Cart service | 8083 | Cart boundary shell and health |
| Inventory service | 8084 | Inventory boundary shell and health |
| Order service | 8085 | In-memory demo checkout/order creation |
| Payment service | 8086 | Safe mock payment tokens |
| Notification service | 8087 | Notification boundary shell and health |

## Repository layout

```text
api-gateway/          Spring Cloud Gateway + static storefront
product-service/      Catalogue API, JPA entity, repository, Flyway data
order-service/        Demo checkout endpoint
payment-service/      Mock payment endpoint
common-events/        Shared event contract records
docs/                 Architecture, local development, testing, security notes
infrastructure/       Prometheus configuration
docker-compose.yml    Local distributed stack
```

## Current limitations

This is a strong runnable baseline, not a finished enterprise platform. The current code does not yet implement Kafka producers/consumers, transactional outbox, Redis-backed carts, Keycloak route enforcement, service databases for every boundary, OpenAPI/Swagger pages, or Testcontainers integration suites. Those are documented in `docs/audit.md` as the next implementation phase.

## Useful docs

- `docs/audit.md` — honest implementation audit and next priorities
- `docs/architecture.md` — current architecture and planned extensions
- `docs/local-development.md` — day-to-day local workflow
- `docs/testing.md` — verification checklist
- `docs/security.md` — current security posture and production notes
- `docs/github-setup.md` — repository and CI notes

## Development note

The product database uses the Compose volume `product-data-v2`. If you previously ran an older stack and see PostgreSQL credential errors, recreate the containers:

```bash
docker compose down
docker compose up -d --build
```

Never use the Compose development credentials in production.
