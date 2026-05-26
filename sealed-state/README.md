# Project 3 — Sealed State

**Concepts:** State machines with `sealed class` and exhaustive `when`

---

## The problem

Representing a value that can be one of several distinct states is common — a network request is loading, succeeded, or failed; a UI is empty, populated, or in error. In Java this is often modelled with enums (too limited — no per-variant data) or class hierarchies (no compiler help for exhaustiveness).

## sealed class

A `sealed class` is a restricted class hierarchy. All direct subclasses must be defined in the same file. This lets the compiler know the complete set of possible types at compile time.

```kotlin
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int) : NetworkResult<Nothing>()
    object Loading : NetworkResult<Nothing>()
}
```

Each variant can carry its own data. `Success` holds the response, `Error` holds a message and code, `Loading` holds nothing.

## Exhaustive when

When you use `when` on a sealed class **as an expression** (assigning the result or returning it), the compiler requires every subclass to be handled. If you add a new variant to the sealed class later, every `when` that doesn't cover it becomes a compile error.

```kotlin
val label = when (result) {
    is NetworkResult.Loading -> "Loading..."
    is NetworkResult.Success -> "Done: ${result.data}"
    is NetworkResult.Error   -> "Error: ${result.message}"
    // missing a branch here = compile error
}
```

This is a strong guarantee: you cannot forget to handle a new state. The compiler enforces it.

## Smart cast

Inside a `when` branch (or an `if` with `is`), Kotlin automatically narrows the type. You don't need to cast manually:

```kotlin
if (result is NetworkResult.Success) {
    println(result.data)  // result is already NetworkResult.Success<T> here
}
```

## data object vs data class variants

Variants with no data use `data object` (a singleton). Variants with data use `data class` and get `equals`, `hashCode`, and `copy` for free.

`data object` (Kotlin 1.9+) is preferred over plain `object` for sealed variants because it generates a proper `toString()` that returns the name — `"Loading"` instead of an address like `NetworkResult$Loading@3e25a5`.

```kotlin
data object Loading : NetworkResult<Nothing>()
// println(NetworkResult.Loading) → "Loading"
```

## Compared to Java

The closest Java equivalent is a combination of abstract classes, instanceof checks, and manual casting — all with no compiler-enforced exhaustiveness. You can forget a case and the compiler will not warn you. Kotlin's sealed classes move that entire class of bugs to compile time.
