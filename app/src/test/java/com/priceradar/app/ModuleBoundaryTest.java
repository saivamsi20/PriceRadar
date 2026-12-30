package com.priceradar.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.priceradar.testsupport.Covers;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

@Covers("US-T001")
class ModuleBoundaryTest {

    private static final String ROOT = "com.priceradar";
    private static final JavaClasses PRODUCTION = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(ROOT);

    @Test
    void productionCodeRespectsBoundaries() {
        // Guards against rules passing because nothing was imported.
        assertThat(PRODUCTION).extracting(JavaClass::getName)
                .contains(PriceRadarApplication.class.getName(), "com.priceradar.platform.api.PlatformProperties");

        ModuleBoundaryRules.onlyApiIsVisible(ROOT).forEach(rule -> rule.check(PRODUCTION));
        ModuleBoundaryRules.noModuleCycles(ROOT).check(PRODUCTION);
        ModuleBoundaryRules.domainIsFrameworkFree(ROOT).check(PRODUCTION);
        ModuleBoundaryRules.coreDoesNotUseAdapters(ROOT).check(PRODUCTION);
    }

    @Test
    void forbiddenImportIsNamed() {
        var classes = fixtures("archfixture.forbidden");

        assertThatThrownBy(() -> ModuleBoundaryRules.onlyApiIsVisible("archfixture.forbidden")
                        .forEach(rule -> rule.check(classes)))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("BadImporter")
                .hasMessageContaining("Secret");
    }

    @Test
    void packageCycleFails() {
        assertThatThrownBy(() -> ModuleBoundaryRules.noModuleCycles("archfixture.cycle")
                        .check(fixtures("archfixture.cycle")))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Cycle");
    }

    @Test
    void frameworkInDomainFails() {
        assertThatThrownBy(() -> ModuleBoundaryRules.domainIsFrameworkFree("archfixture.layers")
                        .check(fixtures("archfixture.layers")))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("FrameworkInDomain");
    }

    @Test
    void adapterUseFromApplicationFails() {
        assertThatThrownBy(() -> ModuleBoundaryRules.coreDoesNotUseAdapters("archfixture.layers")
                        .check(fixtures("archfixture.layers")))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("UsesAdapter");
    }

    @Test
    void composeDoesNotPublishTheManagementPort() throws IOException {
        assertThat(Files.readString(Path.of("..", "docker-compose.yml"))).doesNotContain("8081");
    }

    private static JavaClasses fixtures(String root) {
        return new ClassFileImporter().importPackages(root);
    }
}
