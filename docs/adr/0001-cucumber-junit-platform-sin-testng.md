# ADR 0001 — Cucumber on JUnit Platform, without TestNG
**Context:** the previous project mixed TestNG and Cucumber; Gradle supports only one engine per task and conflicts appeared.
**Decision:** a single engine (JUnit Platform + `cucumber-junit-platform-engine`), one `@Suite` class as entry point, separate `test` (unit/ArchUnit) and `cucumber` tasks.
**Discarded alternatives:** TestNG + Cucumber (two engines, duplicated listeners); JUnit 4 `@RunWith` (deprecated).
**Consequence:** tag filtering works with `-Dcucumber.filter.tags`.
