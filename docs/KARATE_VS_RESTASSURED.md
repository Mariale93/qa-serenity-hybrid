# Karate vs REST Assured in this project

The same API behavior is tested twice on purpose, so the trade-offs are visible and not just claimed:

| | REST Assured (`src/main` + `src/test`) | Karate (`src/karate`) |
|---|---|---|
| Where | Java: Tasks → ports → REST adapters, Cucumber steps | `.feature` files with Karate's own DSL |
| Run | `./gradlew cucumber -Dcucumber.filter.tags="@api"` | `./gradlew karate` |
| Scenarios | create booking → id; booking → message in the inbox | the same two, plus rooms, branding, login, 409 and 400 |
| Reuse of the framework | Full: same ports, data factory, ArchUnit rules, Allure | None by design: Karate is self-contained |
| Response validation | typed DTOs + JSON Schema (`./gradlew contract`) | `match` with fuzzy markers (`#string`, `#[] #number`) |
| Test data | Datafaker | a small JS helper (`helpers/booking-data.js`) |
| Waiting for async effects | `Eventually` polling | built-in `retry until` |
| Reports | Serenity + Allure (published to GitHub Pages) | Karate HTML (`build/karate-reports`), uploaded as a CI artifact |
| Architecture enforcement | ArchUnit checks the layers | not applicable: there are no layers to check in a feature file |

## What each is better at
**Karate** — fastest to write and read for plain API checks; no Java needed for a new scenario; assertions on JSON are very compact; retries, parallel runs and reports come built in; the same feature files can be reused for Gatling load tests.

**REST Assured with the Screenplay architecture** — best when API calls are part of a larger flow (here: API creates a booking, then the browser checks it); typed objects, refactoring support in the IDE and enforced layering scale better in a large codebase; one set of reports for API and UI.

## Costs of Karate worth knowing
- Logic inside `.feature` files (JavaScript snippets) is harder to debug, refactor and unit-test than Java.
- Its dependencies are isolated here (own source set and `karate-core` only) because they do not share a version set with the JUnit 6 / Jackson set pinned in this project.
- Karate 1.5.x runs on Java 17. Karate 2.x requires Java 21, so an upgrade would be a deliberate change and not a version bump.
- The messages scenario relies on `retry until` with a JavaScript filter: fine for a message list, but it shows where the DSL starts to need code.

## When I would choose which
- API-only service, many endpoints, a team that mixes QA and developers: Karate.
- API + UI flows, a long-lived codebase, strict architecture: REST Assured behind ports, as in this repository.
- Both in one repo is reasonable for a portfolio; in a real team, pick one for the API layer to avoid maintaining two suites.
