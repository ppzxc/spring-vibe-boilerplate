package io.github.ppzxc.boilerplate.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;

/// Checks which code each layer may use.
@AnalyzeClasses(packages = Layers.ROOT, importOptions = DoNotIncludeTests.class)
final class DependencyRulesTest {

    // JavaAccess also covers method references such as Instant::now.
    private static final DescribedPredicate<JavaAccess<?>> READS_THE_CLOCK =
            DescribedPredicate.describe("read the system clock", access -> {
                final String owner = access.getTargetOwner().getName();
                final String name = access.getName();
                return (owner.startsWith("java.time.") && name.matches("now|system.*|tick.*"))
                        || (owner.equals("java.lang.System") && name.matches("currentTimeMillis|nanoTime"))
                        || access.getTarget().getFullName().equals("java.util.Date.<init>()")
                        || (owner.equals("java.util.Calendar") && name.equals("getInstance"));
            });

    @ArchTest
    static final ArchRule domainDependsOnlyOnTheJdk = classes()
            .that()
            .resideInAPackage(Layers.DOMAIN)
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "org.jspecify..", Layers.DOMAIN);

    @ArchTest
    static final ArchRule applicationDependsOnlyOnTheDomain = classes()
            .that()
            .resideInAPackage(Layers.APPLICATION)
            .and()
            .resideOutsideOfPackage(Layers.AUTOCONFIGURE)
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "org.jspecify..", Layers.DOMAIN, Layers.APPLICATION);

    @ArchTest
    static final ArchRule inputAdaptersUseOnlyInputPorts = noClasses()
            .that()
            .resideInAPackage(Layers.INPUT_ADAPTER)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(Layers.DOMAIN, Layers.SERVICE, Layers.OUTPUT_PORT, Layers.OUTPUT_ADAPTER);

    @ArchTest
    static final ArchRule outputAdaptersUseOnlyOutputPortsAndTheDomain = noClasses()
            .that()
            .resideInAPackage(Layers.OUTPUT_ADAPTER)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(Layers.SERVICE, Layers.INPUT_PORT, Layers.INPUT_ADAPTER);

    @ArchTest
    static final ArchRule theCoreDoesNotReadTheClock = noClasses()
            .that()
            .resideInAnyPackage(Layers.DOMAIN, Layers.APPLICATION)
            .should()
            .accessTargetWhere(READS_THE_CLOCK)
            .because("time must come from the caller or an output port");

    @ArchTest
    static final ArchRule packagesHaveNoCycles =
            slices().matching(Layers.ROOT + ".(**)").should().beFreeOfCycles();

    @ArchTest
    static final ArchRule noFieldInjection = GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

    @ArchTest
    static final ArchRule noGenericExceptions = GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;

    @ArchTest
    static final ArchRule noStandardStreams = GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;

    private DependencyRulesTest() {}
}
