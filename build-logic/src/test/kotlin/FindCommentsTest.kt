import kotlin.test.Test
import kotlin.test.assertEquals

class FindCommentsTest {
	@Test
	fun `every kind of comment is found with its line`() {
		val source = "int a; // one\n/* two\n more */ int b;\n@SuppressWarnings(\"x\")\nint c = 1 /* three */ + 2;"
		assertEquals(listOf(1 to "// one", 2 to "/* two", 4 to "@SuppressWarnings", 5 to "/* three */"), findComments(source))
	}

	@Test
	fun `documentation is a comment`() {
		assertEquals(listOf(1 to "/// Adds.", 2 to "/** Adds. */"), findComments("/// Adds.\n/** Adds. */\nint add();"))
	}

	@Test
	fun `text that looks like a comment is not one`() {
		val quotes = "\"\"\""
		val source = "a(\"http://x /* y */\", \"\\\" // z\", '\"', '/');\nb($quotes\n // text \\$quotes // more\n$quotes);"
		assertEquals(emptyList(), findComments(source))
	}

	@Test
	fun `a comment after a string is found`() {
		assertEquals(listOf(1 to "// real"), findComments("a('\"', \"//\"); // real"))
	}
}
