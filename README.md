# ReadingList: a small Kotlin Multiplatform proof project

A learning project: a reading-list app with its own backend. One Kotlin codebase, three consumers. It is not production code.

- **Backend:** Kotlin + Spring Boot
- **Shared code:** Kotlin Multiplatform (models, validation rules, API client, repository)
- **Android:** Jetpack Compose
- **iOS:** SwiftUI on top of the shared framework

## Project layout

* [/server](./server/src/main/kotlin) is the Spring Boot backend. Code is organized by feature (`books/`), with cross-cutting error handling in `error/`.
* [/core](./core/src) is shared by all targets (server JVM, Android, iOS): the API models, limits and validation rules in [commonMain](./core/src/commonMain/kotlin).
* [/app/sharedLogic](./app/sharedLogic/src) is shared by the apps only (Android, iOS): the HTTP client and repository. Apps create the repository with `createBookRepository(baseUrl)`; the HTTP client (Ktor) is internal to this module. Xcode links the framework built from this module.
* [/app/iosApp](./app/iosApp/iosApp) is the iOS app: a SwiftUI book list with an `@Observable` view model. The Xcode project targets iOS 17.0 and was created with Xcode 15.2.
* [/app/androidApp](./app/androidApp) is the Android app: a Jetpack Compose book list with an androidx `ViewModel` and `StateFlow`.
* [/app/sharedUI](./app/sharedUI/src) is the generated Compose Multiplatform UI module. It is not used: each platform has a native UI.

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

## Architecture

- **The server is layered: controller, service, repository.** Controllers only map HTTP to service calls; the logic lives in the service.
- **Server packages are organized by feature, not by layer.** `com.adelina.readinglist.books` holds the books controller, service, repository and entity. `Application.kt` stays in the root package so component scanning finds every feature package.
- **The JPA entity and the API models are separate classes**, with an explicit mapping step between them.
- **Shared modules hold only what is genuinely shared:** models, API client, repository, and simple logic such as validation rules. There is no shared UI.
- **Each app builds its object graph by hand in one place** (the Android `Application` class, the iOS `App` struct) and sets the base URL there:
  - The Android emulator reaches the host at `http://10.0.2.2:8080`. Cleartext HTTP is allowed for that host only, in `res/xml/network_security_config.xml`.
  - The iOS simulator uses `http://localhost:8080`. No App Transport Security exception is needed, because iOS exempts `localhost`; a physical device would need one.
  - Before production, the base URL would come from build configuration and use HTTPS.

The reasoning behind each choice is in the [decision log](docs/decision-log.md).

## Build, run and test

Start the server first; both apps load the book list from it.

- **Server:** `./gradlew :server:bootRun`. Data is stored in an H2 file under `server/data/` (git-ignored).
- **Android app:** run `androidApp` from Android Studio on an emulator, or `./gradlew :app:androidApp:installDebug`.
- **iOS app:** open `app/iosApp/iosApp.xcodeproj` in Xcode (15.2 or later) and run it on a simulator. A Run Script build phase calls `./gradlew :app:sharedLogic:embedAndSignAppleFrameworkForXcode`, so Xcode builds the Kotlin framework itself; the first build takes a few minutes.

With the server running, the API can be tried by hand:

```sh
curl -i -X POST localhost:8080/books -H 'Content-Type: application/json' -d '{"title":"Dune","author":"Herbert"}'
curl -i 'localhost:8080/books?limit=2'
```

Tests:

| What | Command |
|---|---|
| Shared validation | `./gradlew :core:jvmTest` |
| Server | `./gradlew :server:test` |
| Shared logic | `./gradlew :app:sharedLogic:testAndroidHostTest` |
| Shared logic on iOS | `./gradlew :app:sharedLogic:iosSimulatorArm64Test` |
