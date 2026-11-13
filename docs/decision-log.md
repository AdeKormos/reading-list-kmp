# Decision log

Short entries, newest last. Each says what was decided and why.

## Fri 13 Nov 2026

- **Spring Boot 4.1.2 (Kotlin) replaces the generated Ktor server.** Spring Boot is the most widely used JVM backend framework, and Kotlin lets the server reuse the shared models. Library versions come from the Spring Boot BOM instead of being pinned one by one.
- **Endpoints are `/books`, not `/items`.** It matches the domain and reads better. The list response still wraps entries in a generic `items` field.
- **Server packages are organized by feature (`books/`), not by layer (`controller/`, `service/`…).** Everything about one feature sits together, and a new feature is a new package. `Application.kt` stays in the root package so component scanning finds every feature.
- **Shared models go in `core`; the HTTP client and repository go in `sharedLogic`.** `core` already compiles for JVM, Android and iOS, so the server can use the models. The server never needs the HTTP client. *(Proposed; confirm during Step 1.)*

## Before production (not doing this week)

- Caching: none for now. If added, use Spring's `@Cacheable` or a thread-safe structure, and plan for stale data. A plain `mutableMapOf` in a singleton bean is not thread-safe.
