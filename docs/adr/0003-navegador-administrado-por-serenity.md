# ADR 0003 — The browser is managed by Serenity
**Context:** a custom WebDriver factory requires wrapping the driver (`WebDriverFacade`) or Targets fail with ClassCastException; it also opens Chrome even in API-only scenarios.
**Decision:** `OnlineCast` for `@hybrid`/`@ui` scenarios (driver, screenshots and shutdown handled by Serenity; browser and headless set through `serenity.conf`/`-D`), and a `Cast` without a browser for `@api`.
**Discarded alternatives:** a custom `WebDriverFactory` (more code, more risk); WebDriverManager (Selenium Manager already resolves the driver).
**Consequence:** switching browsers or moving to Grid/Selenoid is configuration (`webdriver.driver`, `webdriver.remote.url`), not code.
