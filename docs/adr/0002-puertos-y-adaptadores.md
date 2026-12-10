# ADR 0002 — Ports and adapters for the API
**Context:** Tasks called REST Assured directly; switching clients or simulating the backend meant touching all of them.
**Decision:** ports (`BookingApi`, `AdminAuthApi`, `MessageApi`) in `application.port`; REST adapters in `infrastructure.api`; composition in the `CallTheBackend` ability.
**Discarded alternatives:** a static API utility class (coupling); Retrofit (useful, but adds a dependency without need here).
**Consequence:** ArchUnit forbids Tasks/Questions from importing REST Assured, Jackson or infrastructure.
