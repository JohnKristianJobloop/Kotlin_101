data class User(val name: String, val age: Int, val email: String?)

data class Point(val x: Double, val y: Double) {
    fun distanceTo(other: Point): Double {
        val dx = x - other.x
        val dy = y - other.y
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}

// A regular class for comparison — no data keyword
class UserJavaStyle(val name: String, val age: Int) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UserJavaStyle) return false
        return name == other.name && age == other.age
    }

    override fun hashCode(): Int = 31 * name.hashCode() + age

    override fun toString(): String = "UserJavaStyle(name=$name, age=$age)"
}

fun main() {
    // --- toString is automatic ---
    val alice = User("Alice", 30, "alice@example.com")
    println(alice)

    // --- equals compares by value, not reference ---
    val alice2 = User("Alice", 30, "alice@example.com")
    println("alice == alice2: ${alice == alice2}")   // true
    println("alice === alice2: ${alice === alice2}") // false — different objects

    // --- copy: create a modified version without mutating ---
    val olderAlice = alice.copy(age = 31)
    val noEmail = alice.copy(email = null)
    println("Original: $alice")
    println("copy(age=31): $olderAlice")
    println("copy(email=null): $noEmail")

    // --- destructuring ---
    val (name, age, email) = alice
    println("Destructured — name: $name, age: $age, email: $email")

    // --- data classes work well as map keys (hashCode is value-based) ---
    val scores = mapOf(
        User("Bob", 25, null) to 88,
        User("Carol", 27, null) to 95
    )
    println("Score for Bob: ${scores[User("Bob", 25, null)]}")

    // --- custom methods work fine alongside generated ones ---
    val origin = Point(0.0, 0.0)
    val target = Point(3.0, 4.0)
    println("Distance from $origin to $target: ${origin.distanceTo(target)}")

    // --- compare boilerplate ---
    val javaStyle = UserJavaStyle("Alice", 30)
    val javaStyle2 = UserJavaStyle("Alice", 30)
    println("\nJava-style class: $javaStyle")
    println("Java-style equals: ${javaStyle == javaStyle2}")
    println("(Required manually writing equals, hashCode, and toString)")
}
