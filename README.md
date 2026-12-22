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
./mvnw verify           # tests + Spotless format check + 91% JaCoCo coverage gate
./mvnw spotless:apply   # format the code
```

CI (`.github/workflows/ci.yml`) runs `./mvnw verify` on every pull request and on `main`.
The coverage report is written to `target/site/jacoco/index.html`.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/health` | Service status |

## Pull requests

| Problem | PR |
|---|---|
| P1 Items and orders API | |
| P2 Order search | |
| P3 Daily limits | |
| P4 Cancellation and daily collection | |

Assumptions and trade-offs are written up in each PR. Changes are listed in [CHANGELOG.md](CHANGELOG.md).
