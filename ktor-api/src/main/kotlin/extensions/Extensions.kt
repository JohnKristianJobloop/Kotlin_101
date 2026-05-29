package extensions

import models.Employee

// --- Extension functions on built-in types ---
// Same pattern as the extension-functions module, now used for input validation.

fun String.isValidEmail(): Boolean = contains("@") && contains(".")

fun String.isValidName(): Boolean = isNotBlank() && length >= 2

// --- Extension function on a custom type ---
fun Employee.toSummary(): String = "$name ($department) — \$$salary"

// --- Extension function on a collection ---
fun List<Employee>.topEarner(): Employee? = maxByOrNull { it.salary }
