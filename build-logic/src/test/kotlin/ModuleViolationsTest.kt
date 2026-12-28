import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ModuleViolationsTest {
	@Test
	fun `a clean module has no violations`() {
		assertEquals(emptyList(), moduleViolations("app-application", true, setOf("app-domain"), setOf("org.jspecify:jspecify:1.0.1")))
		assertEquals(emptyList(), moduleViolations("app-adapter-input-http", true, setOf("app-application"), setOf("org.springframework:spring-web:7")))
	}

	@Test
	fun `an unknown name is rejected`() {
		assertEquals(1, moduleViolations("app-utils", false, emptySet(), emptySet()).size)
	}

	@Test
	fun `the core rejects libraries, wrong dependencies and other conventions`() {
		assertEquals(3, moduleViolations("app-domain", false, setOf("app-application"), setOf("com.google.guava:guava:33")).size)
	}

	@Test
	fun `an input adapter must not reach the domain or an output adapter`() {
		assertEquals(2, moduleViolations("app-adapter-input-http", true, setOf("app-domain", "app-adapter-output-data"), emptySet()).size)
	}

	@Test
	fun `every module with logic needs the mutation test`() {
		listOf("app-domain", "app-application", "app-application-autoconfigure", "app-adapter-input-http", "app-adapter-output-data")
			.forEach { assertEquals(1, moduleViolations(it, false, emptySet(), emptySet()).size, it) }
		listOf("app-boot", "app-architecture-test")
			.forEach { assertEquals(emptyList(), moduleViolations(it, false, emptySet(), emptySet()), it) }
	}

	@Test
	fun `a disabled rule needs a reason`() {
		assertEquals(mapOf("Var" to "why"), parseReasons("Var=why"))
		assertFailsWith<IllegalArgumentException> { parseReasons("Var=") }
	}
}
