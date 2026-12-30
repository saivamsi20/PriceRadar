package com.priceradar.app;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.lang.ArchRule;
import java.util.ArrayList;
import java.util.List;

/** Boundary rules, parameterised by root package so that fixtures can prove they fail. */
final class ModuleBoundaryRules {

    private static final List<String> MODULES =
            List.of("platform", "auth", "catalog", "scraper", "price", "alert", "scheduler", "app");

    private ModuleBoundaryRules() {}

    static List<ArchRule> onlyApiIsVisible(String root) {
        var rules = new ArrayList<ArchRule>();
        for (String module : MODULES) {
            String own = root + "." + module + "..";
            String api = root + "." + module + ".api..";
            rules.add(noClasses()
                    .that().resideOutsideOfPackage(own)
                    .should().dependOnClassesThat(resideInAPackage(own).and(not(resideInAPackage(api))))
                    .allowEmptyShould(true));
        }
        return rules;
    }

    static ArchRule noModuleCycles(String root) {
        return slices().matching(root + ".(*)..").should().beFreeOfCycles().allowEmptyShould(true);
    }

    static ArchRule domainIsFrameworkFree(String root) {
        return noClasses()
                .that().resideInAPackage(root + ".*.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "jakarta.persistence..", "jakarta.servlet..", "jakarta.ws..")
                .allowEmptyShould(true);
    }

    static ArchRule coreDoesNotUseAdapters(String root) {
        return noClasses()
                .that().resideInAnyPackage(root + ".*.domain..", root + ".*.application..")
                .should().dependOnClassesThat().resideInAPackage(root + ".*.adapter..")
                .allowEmptyShould(true);
    }
}
