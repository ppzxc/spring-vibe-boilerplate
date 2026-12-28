/** No failure database and no committed seed: every run explores new inputs on every machine. */
val jqwikSettings: Map<String, String> = mapOf(
	"jqwik.database" to "",
	"jqwik.seeds.whenfixed" to "FAIL",
)
