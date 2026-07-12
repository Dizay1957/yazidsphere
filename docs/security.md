# Security

## Current state

- Keycloak is included in Docker Compose for development.
- Gateway and services are not yet enforcing OAuth/OIDC tokens.
- Development CORS is permissive.
- Compose credentials are local-only and must not be reused in production.

## Production hardening checklist

- Validate JWTs at the gateway.
- Enforce service-to-service authentication or private networking.
- Replace development secrets with environment-managed secrets.
- Restrict CORS to trusted origins.
- Terminate TLS at the ingress/load balancer.
- Add authorization tests for protected routes.
- Do not expose internal service ports publicly.
