# Architecture

```
screenplay (Tasks · Questions · Interactions · Targets · Abilities)
      │  uses ports         │ only Abilities compose adapters
      ▼                     ▼
application.port  ◄──── infrastructure.api (REST Assured + Jackson)
      │
      ▼
domain (Booking, BookingDates, RegisteredBooking, AdminSession)

utilities with no upward dependencies: config · support · data
```

**Dependency rule:** arrows only point towards the domain. `ArchitectureRulesTest` (ArchUnit) makes breaking it fail `./gradlew test` in the PR.

## Hybrid scenario flow
1. `CreateBookingViaApi` generates valid data (Datafaker) and calls the `BookingApi` port (retries on 409).
2. `AuthenticateAsAdmin` gets `{"token":"…"}` through the API and stores it in `TestContext`.
3. `BypassLoginAndOpenAdminPanel` opens the domain, injects the `token` cookie, reloads and waits for the *Messages* menu (4 phases, each with its own error message).
4. `OpenMessagesSection` → `NewBookingMessageIsListed` looks for the row "first last name → You have a new booking!" (reloads up to 4 times: another microservice generates the message).

## SOLID with examples from this repo
- **S**: `HttpClient` is the only thing that talks to REST Assured; `AdminTargets` is the only thing that knows selectors.
- **O**: a new API (e.g. rooms) = a new port + adapter, without touching existing Tasks.
- **L**: any `BookingApi` (REST, mock) is interchangeable in `CallTheBackend.using(...)`.
- **I**: three small ports instead of one giant "ApiGateway".
- **D**: Tasks depend on `BookingApi`, not on REST Assured. For the UI, only Interactions and Targets touch the Selenium driver (ADR 0005); Tasks and Questions compose Interactions.
