# ReadingList: a small Kotlin Multiplatform proof project

A learning project: a reading-list app with its own backend. One Kotlin codebase, three consumers. It is not production code; see `docs/decision-log.md` for the decisions made along the way and what would change before production.

- **Backend:** Kotlin + Spring Boot
- **Shared code:** Kotlin Multiplatform (models, validation rules, API client, repository)
- **Android:** Jetpack Compose
- **iOS:** SwiftUI on top of the shared framework

Package / application ID: `com.adelina.readinglist`
Build tool: Gradle (Kotlin DSL)

## Project layout

* [/server](./server/src/main/kotlin) is the Spring Boot backend. Code is organized by feature (`books/`), with cross-cutting error handling in `error/`.
* [/core](./core/src) is shared by all targets (server JVM, Android, iOS): the API models, limits and validation rules in [commonMain](./core/src/commonMain/kotlin).
* [/app/sharedLogic](./app/sharedLogic/src) is shared by the apps only (Android, iOS): the HTTP client and repository. Xcode links the framework built from this module.
* [/app/iosApp](./app/iosApp/iosApp) is the iOS application entry point and its SwiftUI code.
* [/app/androidApp](./app/androidApp) is the Android application.
* [/app/sharedUI](./app/sharedUI/src) is the generated Compose Multiplatform UI module. It is not used: each platform has a native UI.

## Decisions

| Decision | Choice | Reason |
|---|---|---|
| Backend | Kotlin + Spring Boot | Spring Boot is the most widely used JVM backend framework; Kotlin lets the server, Android and iOS reuse the same shared models. The structure (controller, service, repository) is the same in Java |
| UI | Native on each platform (Compose, SwiftUI) | Explore real native development on both platforms; share logic, not UI |
| Build tool | Gradle, Kotlin DSL | Spring Boot and KMP both assume it |
| Domain | Reading list | Trivial on purpose |
| Persistence | H2 + JPA | PostgreSQL, Flyway, Docker and OpenAPI are out of scope; described as next steps |

More detailed decisions are in [`docs/decision-log.md`](docs/decision-log.md).

## Domain and API

**Book**: `id`, `title`, `author`, `status` (`TO_READ`, `READING`, `FINISHED`), `notes`.

Shared models (in `core`, `kotlinx.serialization`): `Book`, `BookStatus`, `CreateBookRequest`, `BookPage`, `ErrorResponse`. On the server, a **separate JPA entity** is mapped to and from the shared models.

| Endpoint | Behavior |
|---|---|
| `POST /books` | Validate (title and author not blank, max lengths). Returns **201** with the created book; **422** with the standard error body on failure |
| `GET /books/{id}` | Return the book, or **404** with the standard error body |
| `GET /books?cursor=&limit=` | Order by id ascending; return `{ "items": [...], "nextCursor": ... }`; `nextCursor` is null on the last page |

Standard error body:

```json
{ "error": "validation_failed", "fields": { "title": "must not be blank" } }
```

For 404 the same shape is used, e.g. `{ "error": "not_found" }`; unreadable requests return 400 `{ "error": "malformed_request" }`. Errors are handled in one `@RestControllerAdvice`.

## Architecture rules

- Server layering: controller, service, repository. No logic in controllers.
- Server packages are organized by feature, not by layer: `com.adelina.readinglist.books` holds the books controller, service, repository and entity. `Application.kt` stays in the root package so component scanning finds every feature package.
- Keep entity and DTO separate, with an explicit mapping step.
- Shared modules hold only what is genuinely shared: models, API client, repository, simple logic such as validation rules. No UI.
- Base URL must be configurable per platform, not hardcoded:
  - Android emulator reaches the host at `http://10.0.2.2:8080`
  - iOS simulator uses `http://localhost:8080`, and needs an App Transport Security exception for plain http in development only

## Known gotchas

- Spring and JPA need open classes: the `kotlin-spring` and `kotlin-jpa` compiler plugins, plus `allOpen` for JPA annotations.
- Keep one Kotlin version across the KMP build and the Spring Boot module.
- The server can only use shared code from a module with a JVM target (`core`).
- In kotlinx.serialization, a nullable property is only optional if it has a default value. The server omits null fields from JSON, so nullable fields in shared models need `= null`.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Server: `./gradlew :server:bootRun` (data is stored in an H2 file under `server/data/`, git-ignored)
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Shared validation tests: `./gradlew :core:jvmTest`
- Server tests: `./gradlew :server:test`
- Android tests: `./gradlew :app:sharedUI:testAndroidHostTest :app:sharedLogic:testAndroidHostTest`
- iOS tests: `./gradlew :app:sharedLogic:iosSimulatorArm64Test`

### Checking a change works

Run these from the project root. Pick the ones for the part you changed.

| You changed | Run | Expect |
|---|---|---|
| Anything in `core` | `./gradlew :core:jvmTest :core:compileKotlinIosSimulatorArm64` | `BUILD SUCCESSFUL` (tests pass, and it compiles for iOS too) |
| Server code | `./gradlew :server:test` | `BUILD SUCCESSFUL`. On failure, open `server/build/reports/tests/test/index.html` |
| Server endpoints, by hand | Terminal 1: `./gradlew :server:bootRun` (wait for `Started ApplicationKt`). Terminal 2: `curl -i localhost:8080/...` | The status line and JSON body you expected. Stop the server with Ctrl+C |
| POST with a body | `curl -i -X POST localhost:8080/books -H 'Content-Type: application/json' -d '{"title":"Dune","author":"Herbert"}'` | `201` with the created book, or `422` with the error body |
| Shared logic | `./gradlew :app:sharedLogic:testAndroidHostTest` | `BUILD SUCCESSFUL` |
| Android app | `./gradlew :app:androidApp:assembleDebug`, then run it from Android Studio | App installs and shows data |
| Gradle files | `./gradlew help` | Configuration succeeds (fast check for typos in `build.gradle.kts`) |
| Everything, before committing | `./gradlew :core:jvmTest :server:test :app:sharedLogic:testAndroidHostTest :app:androidApp:assembleDebug` | `BUILD SUCCESSFUL` |

Tips: `--console=plain` gives readable logs; `--stacktrace` shows where a build error comes from. Quote URLs with query strings in zsh (`curl 'localhost:8080/books?limit=2'`), because `?` is a wildcard. If port 8080 is busy, a server is still running: `lsof -i :8080` shows its process id, then `kill <pid>`.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
