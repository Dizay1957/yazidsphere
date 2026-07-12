# Security

Keycloak is the intended identity provider. Production deployments must validate JWTs at the gateway and each business service, map realm roles to authorities, use TLS, rotate secrets, and keep internal services off public networks.
