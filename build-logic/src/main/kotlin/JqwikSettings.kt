/** Every run explores 1000 new inputs on every machine: no failure database and no committed seed. */
val jqwikSettings: Map<String, String> = mapOf(
	"jqwik.tries.default" to "1000",
	"jqwik.database" to "",
	"jqwik.seeds.whenfixed" to "FAIL",
)
