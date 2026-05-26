data class Employee(val name: String, val department: String, val salary: Int)

fun main() {
    // --- Immutable vs mutable collections ---
    val immutable = listOf(1, 2, 3, 4, 5)
    val mutable = mutableListOf(1, 2, 3)
    mutable.add(4)
    // immutable.add(6)  // compile error: unresolved reference 'add'

    println("Immutable list: $immutable")
    println("Mutable list after add: $mutable")

    // --- map: transform each element ---
    val doubled = immutable.map { it * 2 }
    val words = listOf("hello", "world", "kotlin")
    val uppercased = words.map { it.uppercase() }
    println("\nmap doubled: $doubled")
    println("map uppercased: $uppercased")

    // --- filter: keep elements matching a predicate ---
    val evens = immutable.filter { it % 2 == 0 }
    val longWords = words.filter { it.length > 4 }
    println("\nfilter evens: $evens")
    println("filter longWords: $longWords")

    // --- fold: reduce to a single value (with a starting accumulator) ---
    val sum = immutable.fold(0) { acc, n -> acc + n }
    val product = immutable.fold(1) { acc, n -> acc * n }
    println("\nfold sum: $sum")
    println("fold product: $product")

    // --- chaining operations ---
    val result = (1..10)
        .filter { it % 2 != 0 }
        .map { it * it }
        .fold(0) { acc, n -> acc + n }
    println("\nSum of squares of odd numbers 1-10: $result")

    // --- groupBy: partition into a Map ---
    val employees = listOf(
        Employee("Alice", "Engineering", 95000),
        Employee("Bob", "Marketing", 72000),
        Employee("Carol", "Engineering", 105000),
        Employee("Dave", "Marketing", 68000),
        Employee("Eve", "Engineering", 88000)
    )

    val byDepartment = employees.groupBy { it.department }
    println("\nGrouped by department:")
    byDepartment.forEach { (dept, people) ->
        println("  $dept: ${people.map { it.name }}")
    }

    // --- associate: build a Map from a list ---
    val salaryByName = employees.associate { it.name to it.salary }
    println("\nSalary by name: $salaryByName")

    // --- flatMap: map then flatten ---
    val sentences = listOf("hello world", "kotlin is great")
    val allWords = sentences.flatMap { it.split(" ") }
    println("\nflatMap words: $allWords")

    // --- sortedBy, maxByOrNull, minByOrNull ---
    val topEarner = employees.maxByOrNull { it.salary }
    val sorted = employees.sortedBy { it.salary }
    println("\nTop earner: ${topEarner?.name} (${topEarner?.salary})")
    println("Sorted by salary: ${sorted.map { "${it.name}:${it.salary}" }}")

    // --- average salary per department ---
    println("\nAverage salary per department:")
    byDepartment.forEach { (dept, people) ->
        val avg = people.map { it.salary }.average()
        println("  $dept: $${"%.0f".format(avg)}")
    }
}
