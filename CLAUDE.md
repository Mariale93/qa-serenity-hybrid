# CLAUDE.md — qa-serenity-hybrid

Guidance for AI coding assistants working in this repository.

## What it is
A hybrid test (the API creates a booking → the admin panel shows it) against a local Restful-Booker-Platform.
Java 17 · Gradle · Serenity BDD Screenplay · Cucumber/JUnit Platform · REST Assured · ArchUnit · Allure + Serenity reports · Gatling (`performance/`).

## Standing rules
1. `src/test/resources/features/**/*.feature` files are the specification: do not change them without explicit approval.
2. Do NOT bump individual versions. The proven set is in `docs/VERSIONES.md` and `build.gradle`; if it must be upgraded, upgrade it as a whole and run `scripts/verify.sh`.
3. Errors: root cause and pattern before patching. State what was run and what was not; do not say "validated" if it did not run.
4. No fixed `sleep`s (use Serenity waits or `Eventually`), no credentials in the repo, no load or scans against third parties.

## Architecture (enforced by `ArchitectureRulesTest`)
`screenplay → infrastructure → application → domain`; `config`, `support` and `data` are utilities.
- `domain`: immutable records, no libraries. `application.port`: interfaces (BookingApi, AdminAuthApi, MessageApi).
- `infrastructure.api`: REST Assured + Jackson (the only part that knows them). `screenplay.abilities.CallTheBackend` is the composition root.
- `screenplay.tasks/questions/interactions`: must not import infrastructure, REST Assured or Jackson.
- `org.openqa.selenium` may only be used in `screenplay.interactions` and `screenplay.targets`; Tasks and Questions reload, inject cookies, etc. through Interactions.

## Serenity conventions (they have already cost errors)
- Tasks/Interactions: public no-argument constructor + static factory.
- The browser is managed by Serenity (`OnlineCast`, serenity.conf). Do not create a WebDriver by hand. API-only scenarios use a `Cast` without a browser (Hooks).
- Do not add TestNG or cucumber-picocontainer. A single reporter set: the one in the `RunCucumberTest` class.
- Targets (XPath) only in `AdminTargets`; quotes in XPath through `XPathText.literal`.
- State between steps: `TestContext` (ThreadLocal).

## Commands
- `./scripts/verify.sh` (or `--no-e2e`) → report `verify-report.txt`.
- `./gradlew test` → unit tests + ArchUnit. `./gradlew cucumber [-Dcucumber.filter.tags="@api"] [-Dheadless.mode=true]` → scenarios.
- `./gradlew contract` → API contract tests (JSON Schema). `./gradlew karate` → Karate API tests (isolated `src/karate` source set).
- `./scripts/perf.sh smoke|load|--check` → Gatling performance tests (see `performance/README.md`).
- SUT: `cd sut && ./scripts/setup.sh && docker compose up -d --build`.
