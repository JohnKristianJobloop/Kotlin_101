sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int) : NetworkResult<Nothing>()
    data object Loading : NetworkResult<Nothing>()
}

sealed class TrafficLight {
    data object Red : TrafficLight()
    data object Yellow : TrafficLight()
    data object Green : TrafficLight()

    fun next(): TrafficLight = when (this) {
        Red    -> Green
        Green  -> Yellow
        Yellow -> Red
    }

    fun canDrive(): Boolean = this == Green
}

data class Article(val title: String, val wordCount: Int)

fun fetchArticle(id: Int): NetworkResult<Article> = when (id) {
    0    -> NetworkResult.Loading
    1    -> NetworkResult.Success(Article("Kotlin Sealed Classes", 1200))
    else -> NetworkResult.Error("Article not found", 404)
}

fun handleResult(result: NetworkResult<Article>) {
    when (result) {
        is NetworkResult.Loading          -> println("Loading...")
        is NetworkResult.Success          -> println("Loaded: '${result.data.title}' (${result.data.wordCount} words)")
        is NetworkResult.Error            -> println("Error ${result.code}: ${result.message}")
    }
}

fun main() {
    // --- Traffic light state machine ---
    println("=== Traffic Light ===")
    var light: TrafficLight = TrafficLight.Red
    repeat(6) {
        println("Light: $light — can drive: ${light.canDrive()}")
        light = light.next()
    }

    // --- Network result with exhaustive when ---
    println("\n=== Network Results ===")
    handleResult(fetchArticle(0))
    handleResult(fetchArticle(1))
    handleResult(fetchArticle(99))

    // --- Smart cast: inside 'is' branch the type is narrowed automatically ---
    println("\n=== Smart Cast ===")
    val result = fetchArticle(1)
    if (result is NetworkResult.Success) {
        // result is automatically cast to NetworkResult.Success<Article> here
        println("Word count: ${result.data.wordCount}")
    }

    // --- Exhaustiveness is enforced by the compiler ---
    // If you remove a branch from a 'when' on a sealed class used as an expression,
    // the code will not compile. This is the key safety property.
    val label = when (light) {
        TrafficLight.Red    -> "Stop"
        TrafficLight.Yellow -> "Caution"
        TrafficLight.Green  -> "Go"
    }
    println("\nCurrent light says: $label")
}
