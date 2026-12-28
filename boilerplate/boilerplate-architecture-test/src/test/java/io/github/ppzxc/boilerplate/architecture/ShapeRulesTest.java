package io.github.ppzxc.boilerplate.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.core.domain.properties.HasModifiers.Predicates.modifier;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// Checks the names and the shape of ports, services and domain types.
@AnalyzeClasses(packages = Layers.ROOT, importOptions = DoNotIncludeTests.class)
final class ShapeRulesTest {

    private static final Map<String, String> RESULT_BY_INPUT = Map.of("Command", "Result", "Query", "View");

    private static final DescribedPredicate<JavaClass> HAS_ONE_MESSAGE_METHOD =
            DescribedPredicate.describe("have one method from *Command to *Result or from *Query to *View", port -> {
                final Set<JavaMethod> methods = port.getMethods();
                return methods.size() == 1 && methods.stream().allMatch(ShapeRulesTest::mapsInputToResult);
            });

    private static final DescribedPredicate<JavaClass> IMPLEMENTS_THE_USE_CASE_OF_THE_SAME_NAME =
            DescribedPredicate.describe("implement only the use case of the same name", service -> {
                final String useCase = service.getSimpleName().replaceFirst("Service$", "UseCase");
                return service.getRawInterfaces().stream()
                        .map(JavaClass::getSimpleName)
                        .toList()
                        .equals(List.of(useCase));
            });

    private static final DescribedPredicate<JavaClass> IS_A_DOMAIN_BUILDING_BLOCK = DescribedPredicate.describe(
            "be a record, an enum, an interface, an exception or a final *Policy",
            type -> type.isRecord()
                    || type.isEnum()
                    || type.isInterface()
                    || type.isAssignableTo(RuntimeException.class)
                    || (type.getSimpleName().endsWith("Policy")
                            && type.getModifiers().contains(JavaModifier.FINAL)));

    @ArchTest
    static final ArchRule USE_CASES_MAP_ONE_MESSAGE_TO_ONE_RESULT = classes()
            .that()
            .resideInAPackage(Layers.INPUT_PORT)
            .and()
            .areInterfaces()
            .and()
            .doNotHaveSimpleName("package-info")
            .should()
            .haveSimpleNameEndingWith("UseCase")
            .andShould(ArchCondition.from(HAS_ONE_MESSAGE_METHOD));

    @ArchTest
    static final ArchRule OUTPUT_PORTS_ARE_INTERFACES_WITH_ONE_METHOD = classes()
            .that()
            .resideInAPackage(Layers.OUTPUT_PORT)
            .and()
            .doNotHaveSimpleName("package-info")
            .should()
            .beInterfaces()
            .andShould()
            .haveSimpleNameEndingWith("Port")
            .andShould(ArchCondition.from(DescribedPredicate.describe(
                    "have one method", port -> port.getMethods().size() == 1)));

    @ArchTest
    static final ArchRule SERVICES_IMPLEMENT_ONE_USE_CASE = classes()
            .that()
            .resideInAPackage(Layers.SERVICE)
            .and()
            .areTopLevelClasses()
            .and()
            .doNotHaveSimpleName("package-info")
            .should()
            .haveSimpleNameEndingWith("Service")
            .andShould(ArchCondition.from(IMPLEMENTS_THE_USE_CASE_OF_THE_SAME_NAME));

    @ArchTest
    static final ArchRule OUTPUT_ADAPTERS_IMPLEMENT_A_PORT = classes()
            .that()
            .resideInAPackage(Layers.OUTPUT_ADAPTER)
            .and()
            .haveSimpleNameEndingWith("Adapter")
            .should()
            .implement(simpleNameEndingWith("Port"));

    @ArchTest
    static final ArchRule DOMAIN_TYPES_ARE_BUILDING_BLOCKS =
            classes().that().resideInAPackage(Layers.DOMAIN).should(ArchCondition.from(IS_A_DOMAIN_BUILDING_BLOCK));

    @ArchTest
    static final ArchRule DOMAIN_FIELDS_ARE_FINAL = fields().that()
            .areDeclaredInClassesThat()
            .resideInAPackage(Layers.DOMAIN)
            .should(ArchCondition.from(modifier(JavaModifier.FINAL)));

    private ShapeRulesTest() {}

    private static boolean mapsInputToResult(final JavaMethod method) {
        final List<JavaClass> parameters = method.getRawParameterTypes();
        final String result = method.getRawReturnType().getSimpleName();
        return parameters.size() == 1
                && RESULT_BY_INPUT.entrySet().stream()
                        .anyMatch(pair -> parameters.getFirst().getSimpleName().endsWith(pair.getKey())
                                && result.endsWith(pair.getValue()));
    }
}
