# Project 5 — Companion Objects and Object Declarations

**Concepts:** Singletons, factory patterns, replacing Java `static`

---

## object declaration

`object` declares a class and its single instance at the same time. It is initialized lazily and thread-safely on first access.

```kotlin
object AppConfig {
    val appName = "KotlinDemo"
    var debugMode = false
}

AppConfig.debugMode = true   // access directly by name — no instance needed
```

There is no constructor, no `getInstance()` call. The runtime manages the single instance. This replaces the Java singleton pattern (double-checked locking, etc.) with a one-liner.

## companion object

A `companion object` is an object that lives inside a class. It replaces Java's `static` members.

```kotlin
class DatabaseConnection private constructor(val url: String) {
    companion object {
        fun getInstance(): DatabaseConnection { ... }
    }
}

DatabaseConnection.getInstance()   // called on the class name, like static
```

Key differences from Java `static`:
- A `companion object` is a real object — it can implement interfaces, be passed around, and have extension functions defined on it.
- The class constructor can be `private`, forcing all creation through the companion, which is the standard factory pattern in Kotlin.

## Factory pattern

A common use of `companion object` is named constructors that make the construction intent explicit:

```kotlin
class Color private constructor(val r: Int, val g: Int, val b: Int) {
    companion object {
        fun fromHex(hex: String): Color { ... }
        val Red = Color(255, 0, 0)
    }
}

val coral = Color.fromHex("#FF6B6B")
val red = Color.Red
```

The `private` constructor prevents `Color(255, 0, 0)` from being called directly outside the class, enforcing use of the named factories.

## object expression

An `object` can also be used inline to create a one-off anonymous object. This replaces Java's anonymous inner classes:

```kotlin
// Java
button.addClickListener(new ClickListener() {
    @Override public void onClick() { System.out.println("clicked"); }
});

// Kotlin
button.addClickListener(object : ClickListener {
    override fun onClick() { println("clicked") }
})
```

## Summary

| Use case | Kotlin | Java |
|----------|--------|------|
| Singleton | `object Foo` | class + private constructor + getInstance() |
| Static methods/fields | `companion object` | `static` keyword |
| Anonymous class | `object : Interface { }` | `new Interface() { }` |
