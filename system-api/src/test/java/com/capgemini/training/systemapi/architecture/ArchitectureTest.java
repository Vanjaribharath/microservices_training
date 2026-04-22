package com.capgemini.training.systemapi.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Day 3 — ArchUnit tests enforce Hexagonal Architecture dependency rules.
 * GOLDEN RULE: Dependencies always point INWARD.
 * Domain → nothing. Application → domain only. Adapters → application + domain.
 */
@AnalyzeClasses(
    packages = "com.capgemini.training.systemapi",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    // ── Rule 1: Domain model must NOT depend on adapters ──────────
    @ArchTest
    static final ArchRule domain_must_not_depend_on_adapters =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..adapter..");

    // ── Rule 2: Domain model must NOT use Spring ──────────────────
    @ArchTest
    static final ArchRule domain_must_not_use_spring =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework..");

    // ── Rule 3: Domain model must NOT use JPA ─────────────────────
    @ArchTest
    static final ArchRule domain_must_not_use_jpa =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("jakarta.persistence..");

    // ── Rule 4: Application ports must NOT depend on adapters ─────
    @ArchTest
    static final ArchRule application_ports_must_not_use_adapters =
        noClasses()
            .that().resideInAPackage("..application.port..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter..");

    // ── Rule 5: Domain must NOT depend on application services ────
    @ArchTest
    static final ArchRule domain_must_not_depend_on_services =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("..application.service..");
}
