// Extension functions on built-in types
fun String.isPalindrome(): Boolean {
    val clean = this.lowercase().filter { it.isLetter() }
    return clean == clean.reversed()
}

fun String.truncate(maxLength: Int, ellipsis: String = "..."): String {
    return if (length <= maxLength) this else take(maxLength) + ellipsis
}

fun Int.isEven() = this % 2 == 0
fun Int.clamp(min: Int, max: Int) = maxOf(min, minOf(max, this))

// Extension on a custom type
data class Temperature(val celsius: Double) {
    val fahrenheit get() = celsius * 9 / 5 + 32
}

fun Temperature.isBoiling() = celsius >= 100.0
fun Temperature.isFreezing() = celsius <= 0.0
fun Temperature.describe(): String = when {
    isBoiling()  -> "$celsius°C — boiling"
    isFreezing() -> "$celsius°C — freezing"
    else         -> "$celsius°C — normal"
}

// Extension on a nullable type — note: orEmpty() and isNullOrBlank() already
// exist in the standard library. These are custom variants to show the pattern.
fun String?.orFallback(default: String) = this ?: default
fun String?.isUsable() = !isNullOrBlank()

// Extension function as a replacement for a Java utility class
// Java: StringUtils.toTitleCase(str), StringUtils.wordCount(str)
fun String.toTitleCase(): String =
    split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }

fun String.wordCount() = trim().split(Regex("\\s+")).size

// Extension with a receiver — enables DSL-style code
fun buildMessage(block: StringBuilder.() -> Unit): String {
    val sb = StringBuilder()
    sb.block()
    return sb.toString()
}

fun main() {
    // --- String extensions ---
    println("=== String extensions ===")
    println("'racecar' isPalindrome: ${"racecar".isPalindrome()}")
    println("'A man a plan a canal Panama' isPalindrome: ${"A man a plan a canal Panama".isPalindrome()}")
    println("'kotlin'.isPalindrome(): ${"kotlin".isPalindrome()}")

    val longTitle = "Introduction to Extension Functions in Kotlin"
    println(longTitle.truncate(30))
    println(longTitle.truncate(30, " →"))

    // --- Int extensions ---
    println("\n=== Int extensions ===")
    println("4.isEven(): ${4.isEven()}")
    println("7.isEven(): ${7.isEven()}")
    println("150.clamp(0, 100): ${150.clamp(0, 100)}")
    println("(-5).clamp(0, 100): ${(-5).clamp(0, 100)}")
    println("42.clamp(0, 100): ${42.clamp(0, 100)}")

    // --- Custom type extensions ---
    println("\n=== Temperature extensions ===")
    listOf(-10.0, 0.0, 37.0, 100.0, 120.0)
        .map { Temperature(it) }
        .forEach { println(it.describe()) }

    // --- Nullable extensions ---
    println("\n=== Nullable extensions ===")
    val maybeNull: String? = null
    println("null.orFallback(\"guest\"): '${maybeNull.orFallback("guest")}'")
    println("null.isUsable(): ${maybeNull.isUsable()}")
    println("'  '.isUsable(): ${"  ".isUsable()}")

    // --- Utility class replacement ---
    println("\n=== Replacing Java utility classes ===")
    println("'hello world'.toTitleCase(): ${"hello world".toTitleCase()}")
    println("'  kotlin is fun  '.wordCount(): ${"  kotlin is fun  ".wordCount()}")

    // --- DSL-style with receiver ---
    println("\n=== DSL-style builder ===")
    val message = buildMessage {
        append("Hello")
        append(", ")
        append("Kotlin")
        appendLine("!")
        append("Built with an extension function receiver.")
    }
    println(message)
}
