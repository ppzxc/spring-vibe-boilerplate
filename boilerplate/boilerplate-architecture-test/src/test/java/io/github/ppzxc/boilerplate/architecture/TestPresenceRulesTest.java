package io.github.ppzxc.boilerplate.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.stream.Stream;
import org.springframework.boot.autoconfigure.AutoConfiguration;

@AnalyzeClasses(packages = Layers.ROOT)
final class TestPresenceRulesTest {

    private static final String TESTABLE = "org.junit.platform.commons.annotation.Testable";
    private static final String SPRING_BOOT_TEST = "org.springframework.boot.test.context.SpringBootTest";

    private static final DescribedPredicate<JavaClass> IS_CREATED_BY_ITS_OWN_TEST = DescribedPredicate.describe(
            "be created by a test in the same package",
            type -> hasTestInSamePackage(
                    type,
                    type.getConstructors().stream()
                            .flatMap(constructor -> constructor.getAccessesToSelf().stream())
                            .map(JavaAccess::getOriginOwner)));

    private static final DescribedPredicate<JavaClass> IS_LOADED_BY_ITS_OWN_TEST = DescribedPredicate.describe(
            "be loaded by a test in the same package",
            type -> hasTestInSamePackage(
                    type, type.getDirectDependenciesToSelf().stream().map(Dependency::getOriginClass)));

    @ArchTest
    static final ArchRule SERVICES_AND_ADAPTERS_HAVE_THEIR_OWN_TEST = classes()
            .that()
            .haveSimpleNameEndingWith("Service")
            .or()
            .haveSimpleNameEndingWith("Adapter")
            .or()
            .areMetaAnnotatedWith("org.springframework.stereotype.Controller")
            .or()
            .areMetaAnnotatedWith("org.springframework.web.bind.annotation.ControllerAdvice")
            .should(ArchCondition.from(IS_CREATED_BY_ITS_OWN_TEST))
            .because("a test of another module does not show which class is wrong");

    @ArchTest
    static final ArchRule AUTO_CONFIGURATIONS_HAVE_THEIR_OWN_TEST = classes()
            .that()
            .areAnnotatedWith(AutoConfiguration.class)
            .should(ArchCondition.from(IS_LOADED_BY_ITS_OWN_TEST))
            .because("an ApplicationContextRunner shows which bean is missing");

    private TestPresenceRulesTest() {}

    @ArchTest
    static void theApplicationHasAnEndToEndTest(final JavaClasses classes) {
        assertThat(classes.stream()
                        .filter(type -> type.isAnnotatedWith(SPRING_BOOT_TEST))
                        .filter(TestPresenceRulesTest::hasTests))
                .as("@SpringBootTest classes with a test")
                .isNotEmpty();
    }

    private static boolean hasTestInSamePackage(final JavaClass type, final Stream<JavaClass> users) {
        return users.filter(user -> user.getPackageName().equals(type.getPackageName()))
                .anyMatch(TestPresenceRulesTest::hasTests);
    }

    private static boolean hasTests(final JavaClass type) {
        return type.getMethods().stream().anyMatch(method -> method.isMetaAnnotatedWith(TESTABLE));
    }
}
