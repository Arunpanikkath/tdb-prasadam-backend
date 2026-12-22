# tdb-prasadam-backend

Prasadam (temple food offering) pre-order service for a temple board. Devotees order in advance for a
collection date and pick up at a temple counter.

**Stack:** Java 21, Spring Boot 3.5, H2, Liquibase, springdoc (Swagger UI), Maven wrapper.

## Run

Needs JDK 21 only.

```sh
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Data is kept in `./data/`. Delete that folder to start clean.

## Test

```sh
./mvnw test             # tests only
./mvnw verify           # tests + Spotless format check + 95% JaCoCo coverage gate
./mvnw spotless:apply   # format the code
```

CI (`.github/workflows/ci.yml`) runs `./mvnw verify` on every pull request and on `main`.
The coverage report is written to `target/site/jacoco/index.html`.

### Try the API in Bruno

The `bruno/` folder is a [Bruno](https://www.usebruno.com) collection with a request for every endpoint, including the
error cases. Each request checks its own response.

1. Start the app with `./mvnw spring-boot:run`.
2. In Bruno choose **Open Collection** and select the `bruno` folder.
3. Pick the **Local** environment at the top right.
4. Run the whole collection, or run the folders in order. Later requests use ids saved by earlier ones.

From a terminal (Node 18+): `cd bruno && npx @usebruno/cli run -r --env Local`

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/health` | Service status |
| GET | `/api/v1/temples` | List temples (1 Sabarimala, 2 Attukal are seeded) |
| POST | `/api/v1/temples/{templeId}/items` | Add an item |
| GET | `/api/v1/temples/{templeId}/items` | List a temple's items |
| GET | `/api/v1/temples/{templeId}/items/{itemId}` | Get an item |
| PUT | `/api/v1/temples/{templeId}/items/{itemId}` | Replace an item (name, price, active, daily limit) |
| POST | `/api/v1/temples/{templeId}/orders` | Place an order |
| GET | `/api/v1/temples/{templeId}/orders` | Search orders by `collectionDate`, `status`, `phone` |
| GET | `/api/v1/orders/{orderId}` | Get an order |
| POST | `/api/v1/orders/{orderId}/cancel` | Cancel an order and free its daily limit |
| GET | `/api/v1/temples/{templeId}/reports/daily-collection` | Daily collection report for a `date` |

Amounts are rupees with two decimals. Business days are in Indian Standard Time.

### Example

```sh
curl -X POST localhost:8080/api/v1/temples/1/items -H "Content-Type: application/json" \
  -d '{"name": "Aravana", "price": 100, "active": true}'

curl -X POST localhost:8080/api/v1/temples/1/orders -H "Content-Type: application/json" \
  -d '{"devoteeName": "Lakshmi", "phone": "9876543210", "collectionCounter": "Pamba",
       "collectionDate": "2027-01-10", "items": [{"itemId": 1, "quantity": 2}]}'
```

### Searching and paging

```sh
curl "localhost:8080/api/v1/temples/1/orders?phone=9876543210"
curl "localhost:8080/api/v1/temples/1/orders?collectionDate=2027-01-10&status=PLACED&limit=50"
```

Orders come newest first, 20 to a page (`limit` allows up to 100). To get the next page, repeat the request with
`cursor` set to the `nextCursor` of the page you have. `nextCursor` is `null` on the last page.

### Daily limits

An item can have a `dailyLimit`, the most that can be ordered for one collection date. Leave it out for no limit.
An order that would go over it is refused with `409 DAILY_LIMIT_EXCEEDED`, and none of its items are ordered.

```sh
curl -X PUT localhost:8080/api/v1/temples/1/items/1 -H "Content-Type: application/json" \
  -d '{"name": "Aravana", "price": 100, "active": true, "dailyLimit": 500}'
```

### Cancellation and daily collection

```sh
curl -X POST localhost:8080/api/v1/orders/1/cancel
curl "localhost:8080/api/v1/temples/1/reports/daily-collection?date=2026-12-22"
```

The report gives the total amount and the count per item for orders **placed** on that day in Indian Standard Time,
whatever their collection date. Cancelled orders are left out, so cancelling an order changes the report of the day it
was placed.

### Errors

Every error has the same body:

```json
{"error": {"code": "VALIDATION_ERROR", "message": "Request is invalid",
           "details": [{"field": "phone", "issue": "must be a 10-digit Indian mobile number"}]}}
```

| Status | Meaning |
|---|---|
| 400 | Malformed or invalid input |
| 404 | Unknown resource in the path |
| 409 | Clashes with current data, for example a duplicate item name a full daily limit or an order already cancelled |
| 422 | Valid input the business rules refuse, for example an inactive item |

## Database

Liquibase owns the schema. Changesets are in `src/main/resources/db/changelog` and run at startup.

## Pull requests

| Problem | PR |
|---|---|
| P1 Items and orders API | [#2](https://github.com/Arunpanikkath/tdb-prasadam-backend/pull/2) |
| P2 Order search | [#4](https://github.com/Arunpanikkath/tdb-prasadam-backend/pull/4) |
| P3 Daily limits | [#6](https://github.com/Arunpanikkath/tdb-prasadam-backend/pull/6) |
| P4 Cancellation and daily collection | [#8](https://github.com/Arunpanikkath/tdb-prasadam-backend/pull/8) |

Assumptions and trade-offs are written up in each PR. Changes are listed in [CHANGELOG.md](CHANGELOG.md).
