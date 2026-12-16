# Proven version set

| Component | Version | Note |
|---|---|---|
| Java (compilation) | `--release 17` | works with JDK 17+ |
| Serenity BDD | 5.3.11 | brings Selenium 4.46.0 and Cucumber 7.34.2 |
| Selenium | 4.46.0 | same as Serenity 5.3.11 |
| Cucumber (BOM) | 7.34.2 | aligned with `allure-cucumber7-jvm` |
| JUnit (BOM) | 6.0.3 | pair that Serenity 5.3.11 builds with alongside Cucumber 7.34.2 |
| Jackson | 2.21.3 | |
| REST Assured | 5.5.0 | |
| Datafaker | 2.4.2 | |
| ArchUnit | 1.4.1 | |
| Allure Gradle plugin | `io.qameta.allure` 3.0.1 (Allure CLI 2.29.0) | verified working with this project; earlier 4.x attempts required Allure 3 + Node and failed |
| allure-cucumber7-jvm / allure-rest-assured | 2.29.0 | |
| Karate (`src/karate`) | `io.karatelabs:karate-core` 1.5.2 | isolated source set, Java 17; Karate 2.x needs Java 21 |
| json-schema-validator | 5.5.0 | same version as REST Assured; schemas are JSON Schema draft-04 |
| Gatling (`performance/`) | 3.16.1 via plugin `io.gatling.gradle` 3.16.1 | independent Gradle build |
| Gradle | 9.3.0 (wrapper) | |

Do not bump individual versions: upgrade the set as a whole and run `./scripts/verify.sh`.
