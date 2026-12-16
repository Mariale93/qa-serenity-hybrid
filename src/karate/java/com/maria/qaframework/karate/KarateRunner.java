package com.maria.qaframework.karate;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;

/**
 * Entry point of the Karate API tests (./gradlew karate). It uses karate-core directly, without the
 * JUnit integration, so Karate's dependencies never mix with the JUnit 6 set used by the main build.
 * The process exits with a non-zero code when any scenario fails, so CI fails too.
 */
public final class KarateRunner {

    private KarateRunner() {
    }

    public static void main(String[] args) {
        Results results = Runner.path("classpath:karate")
                .tags("~@ignore")
                .reportDir("build/karate-reports")
                .parallel(1);

        int failed = results.getFailCount();
        System.out.println("Karate finished: " + failed + " scenario(s) failed. "
                + "Report: build/karate-reports/karate-summary.html");
        if (failed > 0) {
            System.out.println(results.getErrorMessages());
        }
        System.exit(failed > 0 ? 1 : 0);
    }
}