# Changelog

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added
- **P4 Cancellation and daily collection:** cancel an order, which frees its daily limit; a daily report of the total
  amount and count per item, by the IST day orders were placed. Liquibase changeset `006-cancellation-and-report`.
- **P3 Daily limits:** an optional limit per item and collection date, which holds under simultaneous orders.
  Liquibase changeset `005-daily-limits`, which also counts orders that already exist.
- Bruno collection in `bruno/` with checked requests for every endpoint.
- **P2 Order search:** list a temple's orders by collection date, status and phone number, in stable cursor pages.
  Liquibase changeset `004-order-search-indexes`.
- **P1 Items and orders API:** manage a temple's prasadam items; place an order whose total the server
  calculates; get an order by id; one JSON format for all errors; Swagger documentation.
  Liquibase changesets `001-temples-and-items`, `002-orders` and `003-item-name-ignores-case`.
- Base project: Spring Boot 3.5, H2, Liquibase, Swagger UI, health check.
- Build gates: Spotless formatting and 95% JaCoCo line and branch coverage.
- CI pipeline (GitHub Actions) that runs `./mvnw verify` on every pull request and on `main`.
