package com.capgemini.training.middleware.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Day 3 — ArchUnit enforces hexagonal architecture in Middleware.
 * Same rules as system-api: dependencies point inward only.
 */
@AnalyzeClasses(
    packages = "com.capgemini.training.middleware",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class MiddlewareArchitectureTest {

    @ArchTest
    static final ArchRule domain_must_not_depend_on_adapters =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..adapter..");

    @ArchTest
    static final ArchRule domain_must_not_use_spring =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework..");

    @ArchTest
    static final ArchRule application_ports_must_not_depend_on_adapters =
        noClasses()
            .that().resideInAPackage("..application.port..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter..");
}
