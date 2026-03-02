@file:Suppress("unused")

package com.example.kotlinsealedkeyword.models

/**
 * ADVANCED SEALED CLASS PATTERNS
 *
 * These examples demonstrate advanced patterns and techniques
 * for working with sealed classes in production code.
 */

// ============ PATTERN 1: Recursive Sealed Class (Expression Trees) ============
/**
 * Sealed classes can be recursive, useful for representing trees, expressions, etc.
 */
sealed class Expression {
    data class Number(val value: Double) : Expression()
    data class BinaryOp(val left: Expression, val op: String, val right: Expression) : Expression()
    data class UnaryOp(val op: String, val operand: Expression) : Expression()
}

fun evaluateExpression(expr: Expression): Double = when (expr) {
    is Expression.Number -> expr.value
    is Expression.BinaryOp -> {
        val left = evaluateExpression(expr.left)
        val right = evaluateExpression(expr.right)
        when (expr.op) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> if (right != 0.0) left / right else Double.NaN
            else -> Double.NaN
        }
    }
    is Expression.UnaryOp -> {
        val operand = evaluateExpression(expr.operand)
        when (expr.op) {
            "-" -> -operand
            "sqrt" -> kotlin.math.sqrt(operand)
            "abs" -> kotlin.math.abs(operand)
            else -> Double.NaN
        }
    }
}

// ============ PATTERN 2: Generic Sealed Class with Constraints ============
/**
 * Using generics with sealed classes for type-safe containers
 */
sealed class HttpRequest<T> {
    abstract val url: String
    abstract val headers: Map<String, String>

    data class Get<T>(
        override val url: String,
        override val headers: Map<String, String> = emptyMap()
    ) : HttpRequest<T>()

    data class Post<T>(
        override val url: String,
        override val headers: Map<String, String> = emptyMap(),
        val body: String
    ) : HttpRequest<T>()

    data class Put<T>(
        override val url: String,
        override val headers: Map<String, String> = emptyMap(),
        val body: String
    ) : HttpRequest<T>()

    data class Delete<T>(
        override val url: String,
        override val headers: Map<String, String> = emptyMap()
    ) : HttpRequest<T>()
}

// ============ PATTERN 3: Sealed Class with Extension Functions ============
/**
 * Extension functions on sealed classes provide reusable behavior
 */
sealed class DatabaseOperation {
    data class Insert(val tableName: String, val data: Map<String, Any>) : DatabaseOperation()
    data class Update(val tableName: String, val id: String, val data: Map<String, Any>) : DatabaseOperation()
    data class Delete(val tableName: String, val id: String) : DatabaseOperation()
    data class Select(val tableName: String, val query: String) : DatabaseOperation()
}

// Extension function for logging
fun DatabaseOperation.toLogString(): String = when (this) {
    is DatabaseOperation.Insert -> "INSERT INTO ${this.tableName} VALUES ${this.data}"
    is DatabaseOperation.Update -> "UPDATE ${this.tableName} WHERE id=${this.id}"
    is DatabaseOperation.Delete -> "DELETE FROM ${this.tableName} WHERE id=${this.id}"
    is DatabaseOperation.Select -> "SELECT * FROM ${this.tableName} WHERE ${this.query}"
}

// ============ PATTERN 4: Sealed Class in Sealed Interface ============
/**
 * Combining sealed class and sealed interface for complex hierarchies
 */
sealed interface NetworkResult {
    sealed class Success : NetworkResult {
        data class WithData(val data: String) : Success()
        object NoContent : Success()
    }

    sealed class Failure : NetworkResult {
        data class HttpError(val code: Int, val message: String) : Failure()
        data class NetworkException(val exception: Throwable) : Failure()
        object Timeout : Failure()
    }
}

// ============ PATTERN 5: Sealed Class for Builder Pattern ============
/**
 * Using sealed classes to create type-safe builders
 */
sealed class ConfigState {
    object Uninitialized : ConfigState()
    data class Building(val config: MutableMap<String, String>) : ConfigState()
    data class Built(val config: Map<String, String>) : ConfigState()
}

class ConfigBuilder {
    private var state: ConfigState = ConfigState.Uninitialized

    fun build(block: MutableMap<String, String>.() -> Unit): Map<String, String> {
        state = ConfigState.Building(mutableMapOf())
        val map = (state as ConfigState.Building).config
        map.apply(block)
        state = ConfigState.Built(map)
        return (state as ConfigState.Built).config
    }
}

// ============ PATTERN 6: Async Result with Sealed Class ============
/**
 * Advanced async result handling pattern
 */
sealed class AsyncResult<T> {
    class Pending<T> : AsyncResult<T>()
    data class Success<T>(val data: T, val timestamp: Long = System.currentTimeMillis()) : AsyncResult<T>()
    data class Error<T>(val exception: Throwable, val timestamp: Long = System.currentTimeMillis()) : AsyncResult<T>()

    inline fun <R> map(transform: (T) -> R): AsyncResult<R> = when (this) {
        is Pending -> Pending()
        is Success -> Success(transform(this.data), this.timestamp)
        is Error -> Error(this.exception, this.timestamp)
    }

    inline fun fold(
        onPending: () -> String,
        onSuccess: (T) -> String,
        onError: (Throwable) -> String
    ): String = when (this) {
        is Pending -> onPending()
        is Success -> onSuccess(this.data)
        is Error -> onError(this.exception)
    }
}

// ============ PATTERN 7: Command Pattern with Sealed Class ============
/**
 * Classic Command pattern implemented with sealed class
 */
sealed class Command {
    data class CreateUser(val name: String, val email: String) : Command()
    data class DeleteUser(val userId: String) : Command()
    data class UpdateUser(val userId: String, val name: String) : Command()
    data class GetUser(val userId: String) : Command()
}

class CommandHandler {
    fun handle(command: Command): String = when (command) {
        is Command.CreateUser -> "Creating user: ${command.name} with email: ${command.email}"
        is Command.DeleteUser -> "Deleting user: ${command.userId}"
        is Command.UpdateUser -> "Updating user: ${command.userId} to name: ${command.name}"
        is Command.GetUser -> "Fetching user: ${command.userId}"
    }
}

// ============ PATTERN 8: State Machine with Sealed Class ============
/**
 * Implement a state machine using sealed classes
 */
sealed class OrderState {
    object Pending : OrderState()
    object Confirmed : OrderState()
    object Shipped : OrderState()
    data class Delivered(val deliveryDate: Long) : OrderState()
    data class Cancelled(val reason: String) : OrderState()

    fun canTransitionTo(newState: OrderState): Boolean = when {
        this is Pending && (newState is Confirmed || newState is Cancelled) -> true
        this is Confirmed && (newState is Shipped || newState is Cancelled) -> true
        this is Shipped && newState is Delivered -> true
        else -> false
    }
}

// ============ PATTERN 9: Sealed Class for Validation ============
/**
 * Type-safe validation using sealed classes
 */
sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val errorList: List<String>) : ValidationResult()

    fun isValid(): Boolean = this is Valid

    fun getErrors(): List<String> = when (this) {
        is Valid -> emptyList()
        is Invalid -> this.errorList
    }
}

fun validateEmail(email: String): ValidationResult = when {
    email.isEmpty() -> ValidationResult.Invalid(listOf("Email is empty"))
    !email.contains("@") -> ValidationResult.Invalid(listOf("Email must contain @"))
    !email.contains(".") -> ValidationResult.Invalid(listOf("Email must contain ."))
    else -> ValidationResult.Valid
}

// ============ PATTERN 10: Either Type (Result-like) ============
/**
 * Railway-oriented programming using sealed class
 */
sealed class Either<L, R> {
    data class Left<L, R>(val value: L) : Either<L, R>()
    data class Right<L, R>(val value: R) : Either<L, R>()

    inline fun <L2> mapLeft(transform: (L) -> L2): Either<L2, R> = when (this) {
        is Left -> Left(transform(this.value))
        is Right -> Right(this.value)
    }

    inline fun <R2> mapRight(transform: (R) -> R2): Either<L, R2> = when (this) {
        is Left -> Left(this.value)
        is Right -> Right(transform(this.value))
    }

    inline fun <R2> flatMapRight(transform: (R) -> Either<L, R2>): Either<L, R2> = when (this) {
        is Left -> Left(this.value)
        is Right -> transform(this.value)
    }
}

// ============ PATTERN 11: Notification Types (Observer Pattern) ============
sealed class Notification {
    data class Email(val to: String, val subject: String, val body: String) : Notification()
    data class SMS(val phoneNumber: String, val message: String) : Notification()
    data class Push(val deviceId: String, val title: String, val body: String) : Notification()
    data class InApp(val userId: String, val title: String, val body: String) : Notification()
}

// ============ PATTERN 12: Sealed Class with Scope Functions ============
/**
 * Combining sealed classes with Kotlin scope functions for elegant APIs
 */
sealed class RequestConfig {
    data class Basic(val url: String) : RequestConfig()
    data class WithAuth(val url: String, val token: String) : RequestConfig()
    data class WithProxy(val url: String, val proxyUrl: String, val proxyPort: Int) : RequestConfig()
}

fun buildRequest(block: RequestBuilder.() -> Unit): RequestConfig {
    return RequestBuilder().apply(block).build()
}

class RequestBuilder {
    var url: String = ""
    var token: String? = null
    var proxyUrl: String? = null
    var proxyPort: Int? = null

    fun build(): RequestConfig = when {
        proxyUrl != null && proxyPort != null ->
            RequestConfig.WithProxy(url, proxyUrl!!, proxyPort!!)
        token != null ->
            RequestConfig.WithAuth(url, token!!)
        else ->
            RequestConfig.Basic(url)
    }
}

