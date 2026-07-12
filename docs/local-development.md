# Local development

Install Java 21, Maven 3.9+, and Docker. Run `mvn -DskipTests package`, then `docker compose up -d --build`.

The storefront is available at `http://localhost:8088`.

The product service owns its Flyway-managed database. Compose uses the `product-data-v2` volume for PostgreSQL catalogue data. If a stale local database causes authentication problems, run:

```bash
docker compose down
docker compose up -d --build
```

Useful checks:

```bash
curl http://localhost:8088/actuator/health
curl http://localhost:8088/api/v1/products?size=100
```
