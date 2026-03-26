# loyalty-service

Spring Boot 3 (Java 25) loyalty points service.

## Run

- Start Postgres:

```bash
docker compose up -d
```

- Run the app:

```bash
./mvnw spring-boot:run
```

## API (minimal)

- `POST /api/customers`
- `POST /api/customers/{customerId}/loyalty/earn`
- `GET /api/customers/{customerId}/loyalty/balance`
- `POST /api/customers/{customerId}/loyalty/redeem`

