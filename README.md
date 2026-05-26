# Introduction to Kotlin

## History

Kotlin was created by JetBrains, the company behind IntelliJ IDEA, and first released in 2011. The name comes from Kotlin Island near St. Petersburg, Russia — following a pattern JetBrains also used for Java (named after Java Island).

JetBrains had been writing large amounts of Java code for years and found it increasingly painful: too much boilerplate, no null safety, poor type inference, and sluggish modernization. They evaluated Scala as an alternative but found its compile times too slow. So they built their own language.

Key milestones:
- **2011** — First public preview
- **2016** — Kotlin 1.0 released (stable)
- **2017** — Google announces first-class Android support at Google I/O
- **2019** — Google declares Kotlin the preferred language for Android development
- **2022** — Kotlin Multiplatform enters beta, targeting JVM, Android, iOS, JS, and native

Kotlin is now maintained by the Kotlin Foundation, jointly established by JetBrains and Google.

---

## What Makes Kotlin Different

Kotlin is a statically typed, general-purpose language that runs on the JVM (and beyond). It was designed with three goals in mind: **conciseness**, **safety**, and **interoperability**.

### Immutability by default
Kotlin distinguishes between read-only (`val`) and mutable (`var`) variables from day one. Collections have separate immutable and mutable variants. The language nudges you toward immutability at every turn — not by forbidding mutation, but by making the safe path the path of least resistance.

### Null safety
Null pointer exceptions are one of the most common runtime errors in Java. Kotlin eliminates this class of error at the type system level. A type like `String` can never be null; if you need nullability you must declare it explicitly as `String?`. The compiler then forces you to handle the null case before you can use the value.

### Conciseness
Kotlin dramatically reduces boilerplate. Data classes generate `equals`, `hashCode`, `toString`, and `copy` automatically. Type inference removes redundant annotations. Extension functions replace utility classes. A typical Kotlin file is 40–60% shorter than its Java equivalent.

### Interoperability
Kotlin compiles to JVM bytecode and is fully interoperable with Java. You can call any Java library from Kotlin and vice versa, with no wrappers or bridges needed. This means you can adopt Kotlin incrementally — one file at a time — in an existing Java project.

---

## Working with Kotlin

### Tooling
The recommended IDE is **IntelliJ IDEA** (Community edition is free). It has first-class Kotlin support built in: completion, refactoring, a Kotlin REPL, and a Java-to-Kotlin converter.

For Android, **Android Studio** (built on IntelliJ) is the standard.

### Build system
This repository is a Gradle multi-project build. Each sub-project is a self-contained Gradle module. No separate installation is needed — the included Gradle wrapper (`gradlew`) downloads everything automatically.

### Running in IntelliJ IDEA

1. Open IntelliJ IDEA and choose **File → Open**
2. Select this `kotlin_intro` folder and click **OK**
3. IntelliJ will detect the `build.gradle.kts` and offer to import the Gradle project — click **Trust Project**
4. Wait for the Gradle sync to finish (progress bar in the bottom status bar)
5. Open any `src/main/kotlin/Main.kt` file and click the green **▶** button next to `fun main()`

### Running from the terminal

```bash
# Run a specific sub-project
./gradlew :val-vs-var:run
./gradlew :data-classes:run

# Build everything at once
./gradlew build
```

### Project structure

Each sub-project follows the standard Gradle layout:

```
val-vs-var/
├── build.gradle.kts
└── src/
    └── main/
        └── kotlin/
            └── Main.kt
```

### The entry point
Every Kotlin program starts at a top-level `main` function — no class required:

```kotlin
fun main() {
    println("Hello, Kotlin")
}
```

---

## Sub-projects in This Repository

Each sub-project is a self-contained program focused on one concept. They are ordered by complexity.

| # | Folder | Concept |
|---|--------|---------|
| 1 | [`val-vs-var`](./val-vs-var/) | Immutability, type inference, null safety |
| 2 | [`data-classes`](./data-classes/) | Data modeling, `copy()`, boilerplate reduction vs Java |
| 3 | [`sealed-state`](./sealed-state/) | State machines with `sealed class` and `when` |
| 4 | [`collections-functional`](./collections-functional/) | Immutable collections, `map`, `filter`, `fold` |
| 5 | [`companion-and-objects`](./companion-and-objects/) | Singletons, factory patterns, replacing Java `static` |
| 6 | [`extension-functions`](./extension-functions/) | Extending types, replacing utility classes, DSL style |
