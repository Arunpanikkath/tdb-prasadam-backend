# Changelog

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added
- Base project: Spring Boot 3.5, H2, Liquibase, Swagger UI, health check.
- Build gates: Spotless formatting and 91% JaCoCo line and branch coverage.
- CI pipeline (GitHub Actions) that runs `./mvnw verify` on every pull request and on `main`.
