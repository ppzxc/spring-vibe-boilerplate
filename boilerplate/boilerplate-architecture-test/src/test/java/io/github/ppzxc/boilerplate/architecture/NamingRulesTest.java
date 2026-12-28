package io.github.ppzxc.boilerplate.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.function.Predicate;
import org.springframework.boot.autoconfigure.AutoConfiguration;

@AnalyzeClasses(packages = Layers.ROOT, importOptions = DoNotIncludeTests.class)
final class NamingRulesTest {

    @ArchTest
    static final ArchRule NAMES_ARE_NOT_VAGUE = noClasses()
            .should(beNamed(".*(Impl|Utils?|Helper|Manager|Dto|DTO|Vo|VO)"))
            .because("such a suffix does not say what the class does");

    @ArchTest
    static final ArchRule NAMES_ARE_NOT_ABBREVIATED = noClasses()
            .should(beNamed(".*(Cfg|Mgr|Svc|Req|Resp|Ctx|Repo)"))
            .because("a full word needs no explanation");

    @ArchTest
    static final ArchRule INTERFACES_HAVE_NO_PREFIX =
            noClasses().that().areInterfaces().should(beNamed("I[A-Z][a-z].*"));

    @ArchTest
    static final ArchRule ONLY_EXCEPTIONS_ARE_NAMED_EXCEPTION = classes()
            .should(beNamedExactlyWhen(".*Exception", "throwable", type -> type.isAssignableTo(Throwable.class)));

    @ArchTest
    static final ArchRule ONLY_ABSTRACT_CLASSES_ARE_NAMED_ABSTRACT = classes()
            .that()
            .areNotInterfaces()
            .and()
            .areNotEnums()
            .should(beNamedExactlyWhen(
                    "Abstract[A-Z].*", "abstract", type -> type.getModifiers().contains(JavaModifier.ABSTRACT)));

    @ArchTest
    static final ArchRule ONLY_AUTO_CONFIGURATIONS_ARE_NAMED_AUTO_CONFIGURATION = classes()
            .should(beNamedExactlyWhen(
                    ".*AutoConfiguration",
                    "annotated with @AutoConfiguration",
                    type -> type.isAnnotatedWith(AutoConfiguration.class)));

    @ArchTest
    static final ArchRule THE_APPLICATION_CONFIGURATION_HOLDS_ONLY_AUTO_CONFIGURATIONS =
            classesIn(Layers.AUTOCONFIGURE, ".*AutoConfiguration");

    @ArchTest
    static final ArchRule THE_CORE_HAS_NO_PROCESSORS = noClasses()
            .that()
            .resideInAnyPackage(Layers.DOMAIN, Layers.APPLICATION)
            .should(beNamed(".*Processor"))
            .because("the core names the business action instead");

    @ArchTest
    static final ArchRule DOMAIN_TYPES_HAVE_DOMAIN_NAMES = noClasses()
            .that()
            .resideInAPackage(Layers.DOMAIN)
            .should(beNamed(".*(UseCase|Command|Query|Result|View|Service|Port|Adapter|Entity|Repository|Mapper"
                    + "|Controller|Handler|Request|Response|Configuration|Properties)"))
            .because("the suffix belongs to another layer");

    @ArchTest
    static final ArchRule DOMAIN_CONCEPTS_STAY_IN_THE_DOMAIN =
            noClasses().that().resideOutsideOfPackage(Layers.DOMAIN).should(beNamed(".*[a-z0-9](Id|Event|Policy)"));

    @ArchTest
    static final ArchRule IDENTIFIERS_ARE_RECORDS =
            noClasses().that().areNotRecords().should(beNamed(".*[a-z0-9]Id"));

    @ArchTest
    static final ArchRule INPUT_PORTS_HOLD_USE_CASES_AND_THEIR_MESSAGES =
            classesIn(Layers.INPUT_PORT, ".*(UseCase|Command|Result|Query|View|Exception)");

    @ArchTest
    static final ArchRule USE_CASE_METHODS_NAME_THE_BUSINESS_ACTION = noMethods()
            .that()
            .areDeclaredInClassesThat()
            .resideInAPackage(Layers.INPUT_PORT)
            .should()
            .haveNameMatching("(do)?(execute|Execute|handle|Handle|process|Process|perform|run|call|invoke|apply)");

    @ArchTest
    static final ArchRule OUTPUT_PORTS_NAME_WHAT_THEY_DO = noClasses()
            .that()
            .resideInAPackage(Layers.OUTPUT_PORT)
            .should(beNamed("(Handle|Process|Manage|Execute|Perform|Do)[A-Z].*"))
            .because("the verb must say what the application needs");

    @ArchTest
    static final ArchRule SERVICES_STAY_IN_THE_SERVICE_PACKAGE =
            noClasses().that().resideOutsideOfPackage(Layers.SERVICE).should(beNamed(".*Service"));

    @ArchTest
    static final ArchRule HTTP_ADAPTERS_HAVE_KNOWN_ROLES =
            classesIn(Layers.HTTP_ADAPTER, ".*(Controller|ExceptionHandler|Request|Response|AutoConfiguration)");

    @ArchTest
    static final ArchRule PORTS_ARE_IMPLEMENTED_BY_ADAPTERS = classes()
            .that()
            .resideInAPackage(Layers.OUTPUT_ADAPTER)
            .and()
            .implement(simpleNameEndingWith("Port"))
            .should()
            .haveSimpleNameEndingWith("Adapter");

    private NamingRulesTest() {}

    private static ArchRule classesIn(final String layer, final String pattern) {
        return classes()
                .that()
                .resideInAPackage(layer)
                .and()
                .areTopLevelClasses()
                .and()
                .doNotHaveSimpleName("package-info")
                .should(beNamed(pattern));
    }

    private static ArchCondition<JavaClass> beNamed(final String pattern) {
        return ArchCondition.from(DescribedPredicate.describe(
                "be named " + pattern, type -> type.getSimpleName().matches(pattern)));
    }

    private static ArchCondition<JavaClass> beNamedExactlyWhen(
            final String pattern, final String trait, final Predicate<JavaClass> hasTrait) {
        return ArchCondition.from(DescribedPredicate.describe(
                "be named " + pattern + " exactly when it is " + trait,
                type -> type.getSimpleName().matches(pattern) == hasTrait.test(type)));
    }
}
