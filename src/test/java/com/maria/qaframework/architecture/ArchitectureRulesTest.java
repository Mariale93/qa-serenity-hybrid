package com.maria.qaframework.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * The architecture is ENFORCED, not just documented. If someone breaks a layer, the build fails in
 * the PR. Dependency rule:  screenplay → infrastructure → application → domain.
 * (config and support are shared utilities with no upward dependencies.)
 */
class ArchitectureRulesTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.maria.qaframework");
    }

    @Test
    void domain_depends_on_nothing_outside_java() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideOutsideOfPackages("..domain..", "java..")
                .check(classes);
    }

    @Test
    void ports_only_know_the_domain() {
        noClasses().that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideOutsideOfPackages("..domain..", "..application..", "java..")
                .check(classes);
    }

    @Test
    void infrastructure_does_not_know_screenplay() {
        noClasses().that().resideInAPackage("..infrastructure..")
                .should().dependOnClassesThat().resideInAPackage("..screenplay..")
                .check(classes);
    }

    @Test
    void tasks_questions_and_interactions_do_not_know_REST_JSON_or_infrastructure() {
        noClasses().that().resideInAnyPackage("..screenplay.tasks..", "..screenplay.questions..", "..screenplay.interactions..")
                .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "io.restassured..", "com.fasterxml..")
                .check(classes);
    }

    @Test
    void config_and_support_are_utilities_without_upward_dependencies() {
        noClasses().that().resideInAnyPackage("..config..", "..support..")
                .should().dependOnClassesThat().resideInAnyPackage("..domain..", "..application..", "..infrastructure..", "..screenplay..")
                .check(classes);
    }

    @Test
    void browser_driver_is_only_used_by_interactions_and_targets() {
        noClasses().that().resideInAPackage("com.maria.qaframework..")
                .and().resideOutsideOfPackages("..screenplay.interactions..", "..screenplay.targets..")
                .should().dependOnClassesThat().resideInAnyPackage("org.openqa.selenium..")
                .check(classes);
    }

    @Test
    void there_are_no_cycles_between_layers() {
        slices().matching("com.maria.qaframework.(*)..")
                .should().beFreeOfCycles()
                .check(classes);
    }
}
