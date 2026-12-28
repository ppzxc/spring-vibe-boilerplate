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
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/// Checks that every bean is registered. Spring ignores a forgotten bean without an error.
@AnalyzeClasses(packages = Layers.ROOT, importOptions = DoNotIncludeTests.class)
final class RegistrationRulesTest {

    private static final String AUTO_CONFIGURATION = "org.springframework.boot.autoconfigure.AutoConfiguration";
    private static final String IMPORTS = "META-INF/spring/" + AUTO_CONFIGURATION + ".imports";
    private static final String CONTROLLER = "org.springframework.stereotype.Controller";
    private static final String CONTROLLER_ADVICE = "org.springframework.web.bind.annotation.ControllerAdvice";

    private static final DescribedPredicate<JavaClass> IS_IMPORTED = DescribedPredicate.describe(
            "be registered by an @AutoConfiguration class",
            type -> type.getDirectDependenciesToSelf().stream()
                    .anyMatch(dependency -> dependency.getOriginClass().isAnnotatedWith(AUTO_CONFIGURATION)));

    @ArchTest
    static final ArchRule adaptersAreRegistered = classes()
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
    static final ArchRule nothingReliesOnComponentScan = noClasses()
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
    static void importsFilesListEveryAutoConfiguration(final JavaClasses classes) throws IOException {
        final Set<String> declared = classes.stream()
                .filter(type -> type.isAnnotatedWith(AUTO_CONFIGURATION))
                .map(JavaClass::getName)
                .collect(toSet());

        assertThat(registered()).isNotEmpty().isEqualTo(declared);
    }

    private static Set<String> registered() throws IOException {
        final Set<String> names = new HashSet<>();
        for (final URL file :
                Collections.list(Thread.currentThread().getContextClassLoader().getResources(IMPORTS))) {
            new String(file.openStream().readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .filter(line -> line.startsWith(Layers.ROOT))
                    .forEach(names::add);
        }
        return names;
    }
}
