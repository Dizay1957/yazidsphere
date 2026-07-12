# Testing and verification

## Local checks

```bash
mvn -DskipTests package
docker compose config
docker compose up -d --build
```

## Browser checks

- Open `http://localhost:8088`.
- Confirm the homepage, catalogue, product modal, mobile menu, cart drawer, and footer pages render.
- Add at least one item to the bag.
- Use **Secure checkout** and confirm an order panel appears.
- Open the **System** section and confirm service cards render.

## API checks

```powershell
Invoke-WebRequest http://localhost:8088/actuator/health
Invoke-WebRequest http://localhost:8088/api/system/health
Invoke-WebRequest http://localhost:8088/api/v1/products?size=100
```

## CI checks

The GitHub Actions workflow runs:

- Maven package build on Java 21.
- JavaScript syntax check for the static storefront.
- Docker image smoke builds for gateway, product, and order modules.

## Known testing gap

There are not yet automated unit/integration tests. The next serious testing milestone is a Testcontainers suite that starts PostgreSQL and verifies product, order, and gateway routing behavior.
