import java.util.Properties

/** Parses `Name=reason` lines and fails when a disabled rule has no reason. */
fun parseReasons(text: String): Map<String, String> {
	val reasons = Properties().apply { load(text.reader()) }.map { (name, reason) -> "$name" to "$reason".trim() }.toMap()
	val missing = reasons.filterValues(String::isEmpty).keys
	require(missing.isEmpty()) { "Disabled rules need a reason: ${missing.sorted()}" }
	return reasons.toSortedMap()
}
