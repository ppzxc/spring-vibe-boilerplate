package io.github.ppzxc.boilerplate.boot;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.time.Instant;

// allowEmptyShould: rules that target code not written yet must not fail the build.
@AnalyzeClasses(packages = "io.github.ppzxc.boilerplate", importOptions = DoNotIncludeTests.class)
class ArchitectureTest {

	private static final String DOMAIN = "io.github.ppzxc.boilerplate.domain..";
	private static final String APPLICATION = "io.github.ppzxc.boilerplate.application..";
	private static final String AUTOCONFIGURE = "io.github.ppzxc.boilerplate.application.autoconfigure..";

	@ArchTest
	static final ArchRule domainDependsOnlyOnJdk = classes()
		.that().resideInAPackage(DOMAIN)
		.should().onlyDependOnClassesThat().resideInAnyPackage("java..", DOMAIN)
		.allowEmptyShould(true);

	@ArchTest
	static final ArchRule applicationDependsOnlyOnDomain = classes()
		.that().resideInAPackage(APPLICATION).and().resideOutsideOfPackage(AUTOCONFIGURE)
		.should().onlyDependOnClassesThat().resideInAnyPackage("java..", DOMAIN, APPLICATION)
		.allowEmptyShould(true);

	@ArchTest
	static final ArchRule inputAdapterSeesOnlyApplication = noClasses()
		.that().resideInAPackage("..adapter.input..")
		.should().dependOnClassesThat().resideInAnyPackage(DOMAIN, "..adapter.output..");

	@ArchTest
	static final ArchRule outputAdapterDoesNotSeeInputAdapter = noClasses()
		.that().resideInAPackage("..adapter.output..")
		.should().dependOnClassesThat().resideInAPackage("..adapter.input..");

	@ArchTest
	static final ArchRule domainDoesNotReadTheClock = noClasses()
		.that().resideInAPackage(DOMAIN)
		.should().callMethod(Instant.class, "now")
		.allowEmptyShould(true);

	@ArchTest
	static final ArchRule useCasesAreInterfaces = classes()
		.that().resideInAPackage(APPLICATION).and().haveSimpleNameEndingWith("UseCase")
		.should().beInterfaces()
		.allowEmptyShould(true);

}
