package io.github.yaforster.trails;

import org.junit.jupiter.api.DisplayName;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class SdkArchitectureTest {
    @DisplayName("Should keep core and application independent of SDK and transport")
    @Test
    void shouldKeepCoreAndApplicationIndependentOfSdkAndTransport() {
        noClasses().that()
                   .resideInAnyPackage("..core..", "..app..")
                   .should()
                   .dependOnClassesThat()
                   .resideInAnyPackage("..sdk..", "..adapter..")
                   .check(new ClassFileImporter().importPackages("io.github.yaforster.trails.core",
                           "io.github.yaforster.trails.app"));
    }

    @DisplayName("Should keep core independent of application ports")
    @Test
    void shouldKeepCoreIndependentOfApplicationPorts() {
        noClasses().that()
                   .resideInAPackage("..core..")
                   .should()
                   .dependOnClassesThat()
                   .resideInAPackage("..app..")
                   .check(new ClassFileImporter().importPackages("io.github.yaforster.trails.core"));
    }

    @DisplayName("Should keep migrated core and application free of technical adapters")
    @Test
    void shouldKeepMigratedCoreAndApplicationFreeOfTechnicalAdapters() {
        noClasses().that()
                   .resideInAnyPackage("..core..", "..app..")
                   .should()
                   .dependOnClassesThat()
                   .resideInAnyPackage("org.springframework..", "org.openqa.selenium..", "jakarta.persistence..",
                           "org.hibernate..", "org.springframework.mail..")
                   .check(new ClassFileImporter().importPackages("io.github.yaforster.trails.core",
                           "io.github.yaforster.trails.app"));
    }

    @DisplayName("Should not retain the removed plugin or runtime architecture")
    @Test
    void shouldNotRetainTheRemovedPluginOrRuntimeArchitecture() {
        noClasses().should()
                   .dependOnClassesThat()
                   .resideInAnyPackage("..extension..", "..runtime..", "..loader..", "..descriptor..")
                   .check(new ClassFileImporter().importPackages("io.github.yaforster.trails"));
    }

    @DisplayName("Should keep SDK host free of adapter technologies")
    @Test
    void shouldKeepSdkHostFreeOfAdapterTechnologies() {
        noClasses().that()
                   .resideInAPackage("..sdk..")
                   .should()
                   .dependOnClassesThat()
                   .resideInAnyPackage("org.openqa.selenium..", "jakarta.persistence..", "org.hibernate..",
                           "com.mysql..", "org.springframework.mail..", "org.thymeleaf..", "com.openhtmltopdf..",
                           "org.apache.pdfbox..")
                   .check(new ClassFileImporter().importPackages("io.github.yaforster.trails.sdk"));
    }

}
