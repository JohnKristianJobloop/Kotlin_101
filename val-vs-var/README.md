# Project 1 — val vs var

**Concepts:** Immutability, type inference, null safety

---

## val and var

Kotlin has two keywords for declaring variables:

| Keyword | Meaning | Java equivalent |
|---------|---------|-----------------|
| `val` | Read-only reference (assigned once) | `final` |
| `var` | Mutable reference (can be reassigned) | plain variable |

Kotlin's default preference is `val`. The compiler will warn you if you declare a `var` that is never actually reassigned. This is not just style — it matters for thread safety and reasoning about state.

```kotlin
val language = "Kotlin"   // cannot be changed
var score = 0             // can be changed
score = 10                // ok
language = "Java"         // compile error
```

## Type inference

You rarely need to write the type explicitly. Kotlin infers it from the right-hand side. You can add it if you want to be explicit, but it is not required:

```kotlin
val count = 42            // Int
val name = "Alice"        // String
val ratio: Double = 0.75  // explicit — both forms are valid
```

## Null safety

In Java, any reference can be `null` at any time — the compiler won't stop you. This is the source of `NullPointerException`, one of the most common runtime crashes.

Kotlin bakes nullability into the type system. A plain `String` can **never** be null. If you need a nullable value, you must declare it as `String?`:

```kotlin
val name: String = "Alice"    // never null — guaranteed by the compiler
val alias: String? = null     // explicitly nullable
```

Once you have a nullable type, the compiler forces you to handle the null case before you can use the value. The main tools for this:

| Syntax | Name | Behavior |
|--------|------|----------|
| `value?.method()` | Safe call | Returns `null` if `value` is null, otherwise calls method |
| `value ?: fallback` | Elvis operator | Returns `fallback` if `value` is null |
| `value!!.method()` | Not-null assertion | Throws `NullPointerException` if null — use sparingly |

```kotlin
val input: String? = null

val upper = input?.uppercase()       // null
val display = input ?: "Anonymous"   // "Anonymous"
```

The benefit: an entire class of runtime errors becomes a compile-time error. If your code compiles and you have not used `!!`, you have a strong guarantee it will not NPE.
