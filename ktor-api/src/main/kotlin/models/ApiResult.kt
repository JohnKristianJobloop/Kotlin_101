package models

// Mirrors the NetworkResult<T> sealed class from the sealed-state module —
// the same pattern, now doing real work at the HTTP boundary.
// The compiler enforces exhaustive `when` on every handler.
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class NotFound(val message: String) : ApiResult<Nothing>()
    data class Error(val message: String) : ApiResult<Nothing>()
}
