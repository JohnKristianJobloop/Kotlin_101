# Project 2 — Data Classes

**Concepts:** Immutable data modeling, `copy()`, boilerplate reduction vs Java

---

## The problem with Java POJOs

In Java, a plain value-holding class requires a lot of ceremony:

```java
public class User {
    private final String name;
    private final int age;

    public User(String name, int age) { this.name = name; this.age = age; }
    public String getName() { return name; }
    public int getAge() { return age; }

    @Override public boolean equals(Object o) { ... }
    @Override public int hashCode() { ... }
    @Override public String toString() { ... }
}
```

Even with IDE generation, this is 25+ lines of code you have to read, maintain, and keep in sync whenever the class changes.

## Kotlin data classes

Adding the `data` keyword generates all of the above automatically:

```kotlin
data class User(val name: String, val age: Int)
```

That single line gives you:
- **`equals`** — compares by value, not reference
- **`hashCode`** — consistent with `equals`
- **`toString`** — `User(name=Alice, age=30)`
- **`copy`** — create a modified version of an instance
- **`componentN`** — enables destructuring

## copy()

Because data class properties are `val` by default, you never mutate them. Instead you produce a new instance with `copy()`, which lets you override specific fields:

```kotlin
val alice = User("Alice", 30)
val olderAlice = alice.copy(age = 31)   // alice is unchanged
```

This pattern is safe for multi-threaded code — sharing an immutable object across threads requires no locking.

## Destructuring

Data classes generate `component1()`, `component2()`, etc. automatically, which enables destructuring declarations:

```kotlin
val (name, age) = alice
```

This is particularly useful when iterating over a list of data objects or unpacking function return values.

## Value-based equality

`==` on a data class compares field values. This means data class instances work correctly as map keys and in sets, unlike regular classes where `==` compares identity (memory address) by default.

```kotlin
val a = User("Alice", 30)
val b = User("Alice", 30)
println(a == b)   // true  — same values
println(a === b)  // false — different objects in memory
```
