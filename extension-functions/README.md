# Project 6 — Extension Functions

**Concepts:** Extending types without inheritance, replacing utility classes, DSL-style code

---

## What are extension functions?

Extension functions let you add new functions to an existing type without modifying its source code or using inheritance. The extended type is called the **receiver**.

```kotlin
fun String.isPalindrome(): Boolean {
    val clean = this.lowercase().filter { it.isLetter() }
    return clean == clean.reversed()
}

"racecar".isPalindrome()   // true
```

`this` inside the function refers to the instance the function is called on. From the outside, it looks like a method that always existed on `String`.

## The Java alternative: utility classes

In Java, behavior you want to add to existing types ends up in static utility classes:

```java
StringUtils.isPalindrome(str);
StringUtils.truncate(str, 30);
StringUtils.toTitleCase(str);
```

These work, but they read inside-out: the subject is a parameter rather than the receiver, they don't show up in IDE autocomplete on the type, and they accumulate into sprawling static classes.

Extension functions flip this:

```kotlin
str.isPalindrome()
str.truncate(30)
str.toTitleCase()
```

They show up in IDE autocomplete on the type, read left-to-right, and can be organized in whatever file makes sense rather than forced into a utility class.

## Extending nullable types

Extension functions can be defined on nullable types (`String?`). This lets you call them without a null check:

```kotlin
fun String?.orFallback(default: String) = this ?: default

val name: String? = null
name.orFallback("guest")   // "guest" — no NPE, no null check needed
```

The Kotlin standard library already includes `orEmpty()` and `isNullOrBlank()` for `String?`. When writing your own extensions, choose names that do not clash with the stdlib to avoid confusion.

## Extensions on custom types

You can extend your own types too — useful for keeping domain logic out of data classes while still having it read naturally:

```kotlin
fun Temperature.describe(): String = when {
    isBoiling() -> "$celsius°C — boiling"
    ...
}
```

## Function type with receiver (DSL style)

A function parameter can have a receiver type: `StringBuilder.() -> Unit`. Inside such a lambda, `this` is the receiver, enabling DSL-style code that reads like a description of what is being built:

```kotlin
fun buildMessage(block: StringBuilder.() -> Unit): String {
    val sb = StringBuilder()
    sb.block()
    return sb.toString()
}

buildMessage {
    append("Hello")
    appendLine(", Kotlin!")
}
```

Kotlin's standard library uses this pattern heavily — `buildString`, `buildList`, `apply`, and HTML/SQL builder libraries are all built on it.

## What extension functions are not

- They are **not** virtual — they are resolved statically at compile time based on the declared type, not the runtime type.
- They **cannot** access private members of the receiver class.
- They do not modify the class — they are syntactic sugar that compiles to a static function.
