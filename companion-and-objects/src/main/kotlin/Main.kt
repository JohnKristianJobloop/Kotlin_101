// object: a singleton — instantiated exactly once, lazily, by the runtime
object AppConfig {
    val appName = "KotlinDemo"
    val version = "1.0.0"
    var debugMode = false

    fun describe() = "$appName v$version (debug=$debugMode)"
}

// companion object: lives inside a class, replaces Java's static members
class DatabaseConnection private constructor(val url: String) {

    companion object {
        private const val DEFAULT_URL = "jdbc:h2:mem:demo"
        private var instance: DatabaseConnection? = null

        fun getInstance(url: String = DEFAULT_URL): DatabaseConnection =
            instance ?: DatabaseConnection(url).also { instance = it }

        fun isValidUrl(url: String) = url.startsWith("jdbc:")
    }

    fun query(sql: String) = "Result of [$sql] on $url"
}

// Factory pattern using companion object
class Color private constructor(val r: Int, val g: Int, val b: Int) {

    companion object {
        fun fromHex(hex: String): Color {
            val clean = hex.trimStart('#')
            return Color(
                r = clean.substring(0, 2).toInt(16),
                g = clean.substring(2, 4).toInt(16),
                b = clean.substring(4, 6).toInt(16)
            )
        }

        val Red   = Color(255, 0, 0)
        val Green = Color(0, 255, 0)
        val Blue  = Color(0, 0, 255)
    }

    override fun toString() = "Color(r=$r, g=$g, b=$b)"
}

// object expression: anonymous object (replaces Java's anonymous inner class)
interface ClickHandler {
    fun onClick(label: String)
}

fun registerHandler(handler: ClickHandler) {
    handler.onClick("Submit")
}

fun main() {
    // --- Singleton object ---
    println("=== AppConfig (singleton) ===")
    println(AppConfig.describe())
    AppConfig.debugMode = true
    println(AppConfig.describe())
    // AppConfig() — compile error: object cannot be instantiated with ()

    // --- Companion object as factory / singleton ---
    println("\n=== DatabaseConnection (companion object) ===")
    val db1 = DatabaseConnection.getInstance()
    val db2 = DatabaseConnection.getInstance()
    println("Same instance: ${db1 === db2}")
    println(db1.query("SELECT 1"))
    println("Valid URL check: ${DatabaseConnection.isValidUrl("jdbc:postgresql://localhost/mydb")}")
    println("Invalid URL check: ${DatabaseConnection.isValidUrl("http://example.com")}")

    // --- Companion as factory with named constructors ---
    println("\n=== Color factory ===")
    val coral = Color.fromHex("#FF6B6B")
    println("From hex: $coral")
    println("Red constant: ${Color.Red}")
    println("Blue constant: ${Color.Blue}")

    // --- Object expression (anonymous singleton) ---
    println("\n=== Anonymous object ===")
    registerHandler(object : ClickHandler {
        override fun onClick(label: String) {
            println("Button clicked: $label")
        }
    })
}
