fun main() {
    // --- val: read-only reference ---
    val language = "Kotlin"
    val year = 2016
    println("$language reached v1.0 in $year")

    // language = "Java"  // compile error: val cannot be reassigned

    // --- var: mutable reference ---
    var score = 0
    println("Starting score: $score")
    score += 10
    score += 5
    println("Updated score: $score")

    // --- Type inference ---
    val pi = 3.14159          // inferred as Double
    val greeting = "Hello"   // inferred as String
    val count = 42            // inferred as Int
    println("Types inferred — pi: $pi, greeting: $greeting, count: $count")

    // --- Null safety ---
    val name: String = "Alice"
    // name = null           // compile error: String is non-nullable

    val nickname: String? = null   // nullable type requires explicit '?'

    // Safe call: returns null instead of throwing NPE
    val upper = nickname?.uppercase()
    println("Safe call on null: $upper")

    // Elvis operator: provide a fallback when the value is null
    val displayName = nickname ?: "Anonymous"
    println("Display name: $displayName")

    // Safe call chain
    val optionalInput: String? = "  kotlin  "
    val trimmed = optionalInput?.trim()?.replaceFirstChar { it.uppercase() }
    println("Chained safe call: $trimmed")

    // Not-null assertion: throws if null — use only when you are certain
    val definitelyNotNull: String? = "I exist"
    println("Not-null assertion: ${definitelyNotNull!!.length} characters")

    // --- Comparing to Java ---
    // Java: String name = null;  -- compiles fine, blows up at runtime
    // Kotlin forces you to acknowledge nullability at the type level,
    // moving an entire class of runtime errors to compile time.
    demonstrateNullHandling("Kotlin")
    demonstrateNullHandling(null)
}

fun demonstrateNullHandling(input: String?) {
    val result = when {
        input == null        -> "got nothing"
        input.isBlank()      -> "got blank string"
        else                 -> "got '${input.trim()}' (${input.trim().length} chars)"
    }
    println("demonstrateNullHandling: $result")
}
