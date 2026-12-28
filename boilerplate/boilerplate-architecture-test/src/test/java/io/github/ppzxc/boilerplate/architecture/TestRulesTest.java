package io.github.ppzxc.boilerplate.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.properties.HasAnnotations;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@AnalyzeClasses(packages = Layers.ROOT)
final class TestRulesTest {

    private static final String PROPERTY = "net.jqwik.api.Property";
    private static final String JUPITER = "org.junit.jupiter.";

    private static final DescribedPredicate<JavaMethod> HAS_NO_JUPITER_ANNOTATION = DescribedPredicate.describe(
            "not be mixed with JUnit Jupiter annotations",
            method -> Stream.concat(method.getAnnotations().stream(), method.getOwner().getAnnotations().stream())
                    .noneMatch(annotation -> annotation.getRawType().getName().startsWith(JUPITER)));

    private static final DescribedPredicate<JavaClass> IS_HIDDEN_FROM_COVERAGE = DescribedPredicate.describe(
            "have an annotation with Generated in its name",
            type -> Stream.concat(Stream.of(type), type.getCodeUnits().stream())
                    .flatMap(element -> element.getAnnotations().stream())
                    .anyMatch(annotation ->
                            annotation.getRawType().getSimpleName().contains("Generated")));

    @ArchTest
    static final ArchRule PROPERTIES_ARE_NOT_MIXED_WITH_JUPITER = methods()
            .that()
            .areAnnotatedWith(PROPERTY)
            .should(ArchCondition.from(HAS_NO_JUPITER_ANNOTATION))
            .because("jqwik silently skips such a property");

    @ArchTest
    static final ArchRule PROPERTIES_KEEP_THE_DEFAULT_TRIES = noMethods()
            .should(ArchCondition.from(setsTries(PROPERTY)))
            .because("the build sets the number of tries for every property");

    @ArchTest
    static final ArchRule CLASSES_KEEP_THE_DEFAULT_TRIES = noClasses()
            .should(ArchCondition.from(setsTries("net.jqwik.api.PropertyDefaults")))
            .because("the build sets the number of tries for every property");

    @ArchTest
    static final ArchRule PROPERTIES_RECEIVE_THEIR_DATA = noClasses()
            .should()
            .callMethodWhere(DescribedPredicate.describe(
                    "samples an Arbitrary",
                    call -> call.getTargetOwner().getName().startsWith("net.jqwik.api.")
                            && call.getName().matches("sample|sampleStream")))
            .because("only @ForAll parameters report the failing input");

    @ArchTest
    static final ArchRule NO_DISABLED_TEST_CLASSES = noClasses()
            .should()
            .beAnnotatedWith("org.junit.jupiter.api.Disabled")
            .orShould()
            .beAnnotatedWith("net.jqwik.api.Disabled");

    @ArchTest
    static final ArchRule NO_DISABLED_TESTS = noMethods()
            .should()
            .beAnnotatedWith("org.junit.jupiter.api.Disabled")
            .orShould()
            .beAnnotatedWith("net.jqwik.api.Disabled");

    @ArchTest
    static final ArchRule NO_CODE_IS_HIDDEN_FROM_COVERAGE =
            noClasses().should(ArchCondition.from(IS_HIDDEN_FROM_COVERAGE)).because("JaCoCo skips such code");

    private TestRulesTest() {}

    @ArchTest
    static void everyDomainTypeHasAProperty(final JavaClasses classes) {
        final Set<String> covered = classes.stream()
                .flatMap(type -> type.getMethods().stream())
                .filter(method -> method.isAnnotatedWith(PROPERTY))
                .flatMap(TestRulesTest::usedTypes)
                .map(JavaClass::getName)
                .collect(Collectors.toCollection(TreeSet::new));
        final Set<String> domainTypes = classes.stream()
                .filter(JavaClass.Predicates.resideInAPackage(Layers.DOMAIN))
                .filter(type -> !type.isInterface())
                .filter(type -> !type.isAssignableTo(Throwable.class))
                .filter(TestRulesTest::isProductionCode)
                .map(JavaClass::getName)
                .collect(Collectors.toCollection(TreeSet::new));

        assertThat(covered)
                .as("domain types used by a @Property test")
                .isNotEmpty()
                .containsAll(domainTypes);
    }

    private static DescribedPredicate<HasAnnotations<?>> setsTries(final String annotation) {
        return DescribedPredicate.describe(
                "set the tries of @" + annotation,
                element -> element.tryGetAnnotationOfType(annotation)
                        .filter(found -> found.hasExplicitlyDeclaredProperty("tries"))
                        .isPresent());
    }

    private static Stream<JavaClass> usedTypes(final JavaMethod property) {
        return Stream.concat(
                property.getRawParameterTypes().stream(),
                property.getAccessesFromSelf().stream().map(JavaAccess::getTargetOwner));
    }

    private static boolean isProductionCode(final JavaClass type) {
        return type.getSource()
                .map(source -> !source.getUri().toString().contains("/classes/java/test/"))
                .orElse(false);
    }
}
