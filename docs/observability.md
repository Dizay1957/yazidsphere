# Observability

## Implemented

- Spring Boot Actuator health endpoints are exposed by services.
- The gateway adds/propagates `X-Correlation-Id`.
- The gateway exposes `/api/system/health`, which summarizes downstream service health.
- Prometheus and Grafana are available in the local Compose stack.

## Not implemented yet

- Custom business metrics.
- Distributed tracing.
- Structured JSON logging across every service.
- Grafana dashboards committed to the repository.
- Alert rules.

Prometheus configuration lives in `infrastructure/prometheus/prometheus.yml`.
