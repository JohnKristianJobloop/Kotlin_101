# ktor-api. Kotlin in a Real Context

This module wires together the concepts from the other modules into a working HTTP API.

The goal is to show that these features are **tools**, not rules. This project showcases how each tool can be used

---

## The Tools

### Immutability. `val` and data classes

The instinct in many languages is to create an object and mutate it as you go.
Kotlin nudges you the other way: define what something *is*, then derive what it
*becomes* from that. Instead of constantly worry about making sure the state of an object changes over time. You use the original object, to mold and shape a new object representing what you want. 

Every model in this API is a `data class` with `val` fields. An `Employee` cannot
be silently modified by a function somewhere else in the call stack, instead you explicitly create a new one to represent a new state. That constraint turns out to be a feature: when a
`PUT` request arrives, the repository does not touch the original record until a
fully-formed replacement is ready. Notice how we can utilize the generated copy method to generate a new object representing the updated state. Garbage collection makes sure the existing object is dereferenced.

```kotlin
// The original is untouched until the copy is complete.
val updated = existing.copy(
    name       = request.name       ?: existing.name,
    department = request.department ?: existing.department,
    salary     = request.salary     ?: existing.salary,
    email      = request.email      ?: existing.email
)
employees[index] = updated
```

**Reach for immutability** when you want functions to be predictable. 

---

### Sealed Classes. Discriminated Unions

A sealed class is Kotlin's way of saying: *this value is exactly one of these
known shapes, and nothing else*.

That is a discriminated union. Unlike a plain class hierarchy, a sealed class is
*closed*. The compiler knows every possible case. That knowledge lets it enforce
that every `when` expression is exhaustive. Miss a branch, and the code does not compile.

In this API, `ApiResult<T>` models every outcome a repository operation can produce:

```kotlin
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class NotFound(val message: String) : ApiResult<Nothing>()
    data class Error(val message: String) : ApiResult<Nothing>()
}
```

Every route handler must deal with all three. There is no silent fallthrough,
no forgotten null check, no default branch papering over an unhandled case:

```kotlin
when (val result = EmployeeRepository.getById(id)) {
    is ApiResult.Success  -> call.respond(result.data)
    is ApiResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
    is ApiResult.Error    -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse(result.message))
}
```

**Reach for sealed classes** whenever a value can be one of several distinct outcomes
and you want the compiler to guarantee you have handled them all. Notice here how it allows us to handle errors neatly.

---

### Immutability and Discriminated Unions. A Natural Pairing

These two tools reinforce each other in a way that is worth calling out explicitly.

Immutable values travel through your code without changing shape. Sealed classes
describe which shape a value has at any given point. Together, they let you model
a pipeline where each step transforms data into a known, explicit result.
The compiler tracks that you handled every possible outcome at every step.

In this API, the repository produces an immutable `ApiResult<Employee>`. The route
receives it, matches on it, and responds. No shared mutable state crosses that
boundary. The `Success` branch knows it holds a real `Employee`; the `NotFound`
branch knows it holds a message. Neither can be confused with the other, and
neither can be silently ignored.

This pairing is especially useful at boundaries, the edge of a module: the
response from a network call, the result of a database query. Anywhere the
outside world hands you something that might or might not have worked.

---

### State Machines. Guaranteed Behavior from Sealed Classes

A state machine is a system that can be in exactly one state at a time, and that
transitions between states in predictable, controlled ways.

Sealed classes model this naturally. Each subclass *is* a state. A `when` expression
*is* the transition table. Because `when` on a sealed class must be exhaustive, the
compiler guarantees that you have described what happens in every state.

`ApiResult<T>` is itself a small state machine: the result of an operation starts
as one of three states, and the route handler transitions the HTTP response based
on which state it is in. No state is reachable without being handled.

This pattern scales. A payment flow, an order lifecycle, a connection handshake.
Any process with a fixed set of phases and a rule about which transitions are legal
is a candidate. The sealed class defines the possible states; the `when` expression
enforces that transitions are complete.

```kotlin
// The compiler rejects this code if any branch is missing.
// That is the guarantee: the shape of the type forces correctness.
when (val result = EmployeeRepository.delete(id)) {
    is ApiResult.Success  -> call.respond(HttpStatusCode.NoContent)
    is ApiResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
    is ApiResult.Error    -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse(result.message))
}
```

**Reach for sealed-class state machines** when you want the compiler to verify that
every state in a process has been accounted for. It's normal for new developers to be scared of the red squiggly line an IDE will throw at you. Instead
this pattern forces you to embrace it, removing all possibility for your flow to encounter a runtime error. 

---

### Extension Functions. Behavior Without Ownership

Extension functions let you add methods to a type you do not own or do not want to
modify. The `String` class cannot be changed, but you can give it an `isValidEmail()`
method that lives in your codebase and reads like it belongs to the type.

In this API, validation logic lives as extensions rather than as static utility methods:

```kotlin
fun String.isValidEmail(): Boolean = contains("@") && contains(".")
fun String.isValidName(): Boolean  = isNotBlank() && length >= 2
fun Employee.toSummary(): String   = "$name ($department) — \$$salary"
```

The benefit is readability at the call site. `request.email.isValidEmail()` is easier
to follow than `Validator.isValidEmail(request.email)`. This also supports separation of
concerns: the `Employee` model knows nothing about validation rules; the validation
rules know about `Employee` but do not need to be part of it.

**Reach for extension functions** when you want to attach behavior to a type without
polluting the type itself, especially for cross-cutting concerns like validation,
formatting, or convenience transformations.

---

### `object` Singleton Handling

Kotlin's `object` declaration creates a type with exactly one instance, initialized
lazily the first time it is accessed. Unlike a static class, it represents a real object.
It can implement interfaces, be passed as a parameter, and carry state.

`EmployeeRepository` is an `object`. There is no way the program can create a second instance by
accident. Every part of the application that calls `EmployeeRepository.getAll()`
is talking to the same store.

**Reach for `object`** when you have exactly one thing of a kind. Configuration,
a registry, a central store, and you want the language to enforce that singularity
rather than relying on convention.

---

### `companion object` Named Constructors and Factories

A companion object gives a class a place to put factory logic that does not belong
on any instance. The `Employee.create(id, request)` factory reads clearly at the
call site and keeps the construction logic in one place.

```kotlin
companion object {
    fun create(id: Int, request: CreateEmployeeRequest) = Employee(
        id = id, name = request.name, department = request.department,
        salary = request.salary, email = request.email
    )
}
```

This is especially useful when construction involves non-trivial logic, parsing,
validation, mapping from a different representation, that would be awkward as a
constructor parameter list.
Kotlin's generated code, as what happens with the `@Serializable` attribute, is also placed in a companion object. 
The attribute generates a `Serialize()` method that lives in a companion object to your class, even if you don't explicitly define one. 

**Reach for `companion object` factories** when construction is more than passing
arguments through, or when you want multiple named entry points to creating a value.

---

### Functional Collection Pipelines

The `stats` endpoint does not loop and accumulate. It describes how kotlin can transform your data into new representations:

```kotlin
employees
    .groupBy { it.department }
    .map { (dept, people) ->
        DepartmentStats(
            department    = dept,
            employeeCount = people.size,
            averageSalary = people.map { it.salary }.average(),
            topEarner     = people.maxBy { it.salary }.name
        )
    }
    .sortedBy { it.department }
```

Each step is a declaration of intent. `groupBy` says what the structure should be.
`map` says what to derive from each group. `sortedBy` says what order to return.
None of these steps mutate anything. The original list is untouched.

This pairs naturally with immutability. Because none of the intermediate values
are modified, each step can be read in isolation and understood without tracking
state across the whole pipeline.

**Reach for functional pipelines** when transforming or querying collections. When
you want the shape of the code to reflect the shape of the transformation, not the
mechanics of iteration.

---

## Running the API

```bash
./gradlew :ktor-api:run
```

Server starts on `http://localhost:8080`.

| Method   | Path                              | What it demonstrates                          |
|----------|-----------------------------------|-----------------------------------------------|
| `GET`    | `/employees`                      | Null-safe query param + `filter`              |
| `GET`    | `/employees?department=Marketing` | Optional filtering with Elvis `?:`            |
| `GET`    | `/employees/stats`                | `groupBy` + `map` + `average` pipeline        |
| `GET`    | `/employees/{id}`                 | Sealed `ApiResult` + exhaustive `when`        |
| `POST`   | `/employees`                      | Extension validation + companion factory      |
| `PUT`    | `/employees/{id}`                 | `data class .copy()` for immutable update     |
| `DELETE` | `/employees/{id}`                 | Sealed state machine — all outcomes handled   |
