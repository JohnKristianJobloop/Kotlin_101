# Project 4 — Collections and Functional Operations

**Concepts:** Immutable vs mutable collections, `map`, `filter`, `fold`, `groupBy`

---

## Immutable collections by default

Kotlin separates read-only and mutable collection interfaces:

| Read-only | Mutable |
|-----------|---------|
| `listOf()` | `mutableListOf()` |
| `setOf()` | `mutableSetOf()` |
| `mapOf()` | `mutableMapOf()` |

`listOf` returns a `List<T>` — it has no `add`, `remove`, or `set`. The compiler won't let you call them. Mutability must be explicitly opted into with `mutableListOf`.

This matters because passing a `List<T>` to a function is a clear contract: that function cannot modify it. No defensive copies needed.

## Transformation operations

These operations never mutate the original — they return a new collection.

### map
Apply a transformation to every element:
```kotlin
listOf(1, 2, 3).map { it * 2 }   // [2, 4, 6]
```

### filter
Keep only elements matching a condition:
```kotlin
listOf(1, 2, 3, 4).filter { it % 2 == 0 }   // [2, 4]
```

### fold
Reduce a collection to a single value, starting from an initial accumulator:
```kotlin
listOf(1, 2, 3, 4).fold(0) { acc, n -> acc + n }   // 10
```

### flatMap
Map each element to a collection, then flatten the results:
```kotlin
listOf("a b", "c d").flatMap { it.split(" ") }   // [a, b, c, d]
```

### groupBy
Partition a list into a `Map` keyed by some property:
```kotlin
employees.groupBy { it.department }
// Map<String, List<Employee>>
```

## Chaining

These operations compose naturally. Each returns a new collection, which the next operation takes as input:

```kotlin
val result = (1..10)
    .filter { it % 2 != 0 }
    .map { it * it }
    .fold(0) { acc, n -> acc + n }
```

This reads as a pipeline: keep odd numbers, square them, sum the results. No mutation, no intermediate variables, no loop indices.

## Compared to Java

Java gained `Stream` in Java 8, which is similar in capability. But Kotlin's collection API:
- Works directly on `List`/`Set`/`Map` without calling `.stream()` and `.collect()`
- Has no distinction between sequential and parallel pipelines in common usage
- Integrates with Kotlin's null safety (`filterNotNull()`, `maxByOrNull()`)
- Is shorter and more consistent in syntax
