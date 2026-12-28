package io.github.ppzxc.boilerplate.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.Set;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;

/// Checks that every bean is registered. Spring ignores a forgotten bean without an error.
@AnalyzeClasses(packages = Layers.ROOT, importOptions = DoNotIncludeTests.class)
final class RegistrationRulesTest {

    private static final String CONTROLLER = "org.springframework.stereotype.Controller";
    private static final String CONTROLLER_ADVICE = "org.springframework.web.bind.annotation.ControllerAdvice";

    private static final DescribedPredicate<JavaClass> IS_IMPORTED = DescribedPredicate.describe(
            "be registered by an @AutoConfiguration class",
            type -> type.getDirectDependenciesToSelf().stream()
                    .anyMatch(dependency -> dependency.getOriginClass().isAnnotatedWith(AutoConfiguration.class)));

    @ArchTest
    static final ArchRule ADAPTERS_ARE_REGISTERED = classes()
            .that()
            .areMetaAnnotatedWith(CONTROLLER)
            .or()
            .areMetaAnnotatedWith(CONTROLLER_ADVICE)
            .or()
            .haveSimpleNameEndingWith("Adapter")
            .or()
            .resideInAPackage(Layers.SERVICE)
            .and()
            .doNotHaveSimpleName("package-info")
            .should(ArchCondition.from(IS_IMPORTED));

    @ArchTest
    static final ArchRule NOTHING_RELIES_ON_COMPONENT_SCAN = noClasses()
            .should()
            .beAnnotatedWith("org.springframework.stereotype.Component")
            .orShould()
            .beAnnotatedWith("org.springframework.stereotype.Service")
            .orShould()
            .beAnnotatedWith("org.springframework.stereotype.Repository")
            .orShould()
            .beAnnotatedWith("org.springframework.context.annotation.ComponentScan")
            .because("no component scan covers the modules, register beans in the @AutoConfiguration class");

    private RegistrationRulesTest() {}

    @ArchTest
    static void importsFilesListEveryAutoConfiguration(final JavaClasses classes) {
        final Set<String> declared = classes.stream()
                .filter(type -> type.isAnnotatedWith(AutoConfiguration.class))
                .map(JavaClass::getName)
                .collect(toSet());

        assertThat(registered()).isNotEmpty().isEqualTo(declared);
    }

    private static Set<String> registered() {
        return ImportCandidates.load(
                        AutoConfiguration.class, Thread.currentThread().getContextClassLoader())
                .getCandidates()
                .stream()
                .filter(name -> name.startsWith(Layers.ROOT))
                .collect(toSet());
    }
}
