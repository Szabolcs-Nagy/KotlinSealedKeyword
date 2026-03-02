# Sealed Classes & Sealed Interfaces - Educational Application

## Overview

This Android application demonstrates **Sealed Classes** and **Sealed Interfaces** in Kotlin, with comprehensive examples and use cases. The app provides an interactive UI with three tabs showing practical implementations.

## What's Included

### 📱 UI Features
- **3 Interactive Tabs:**
  1. **Sealed Classes** - Definition, examples, and real-world use cases
  2. **Sealed Interfaces** - Definition, examples, and real-world use cases
  3. **Comparison** - Side-by-side comparison with decision guide

### 🔹 Sealed Class Examples

#### 1. **Result<T> Pattern** (Most Common)
```kotlin
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(val exception: Exception, val message: String) : Result<T>()
    class Loading<T> : Result<T>()
}
```
**Use Case:** Handling async operations, API calls, data loading states
**Benefits:** Type-safe, prevents uncovered states, enables exhaustive when expressions

#### 2. **UI State Management**
```kotlin
sealed class UIState {
    object Initial : UIState()
    object Loading : UIState()
    data class Success(val content: String) : UIState()
    data class Error(val message: String) : UIState()
}
```
**Use Case:** Managing view states in Android architecture
**Benefits:** Ensures all UI states are handled, compiler checks completeness

#### 3. **Navigation Events**
```kotlin
sealed class NavigationEvent {
    data class NavigateTo(val route: String) : NavigationEvent()
    object NavigateBack : NavigationEvent()
    data class NavigateWithData(val route: String, val data: String) : NavigationEvent()
}
```
**Use Case:** Navigation in single-activity architecture
**Benefits:** Type-safe navigation, prevents invalid routes

#### 4. **Payment Methods**
```kotlin
sealed class PaymentMethod {
    data class CreditCard(val cardNumber: String, val cvv: String) : PaymentMethod()
    data class PayPal(val email: String) : PaymentMethod()
    data class ApplePay(val tokenId: String) : PaymentMethod()
    data class BankTransfer(val accountNumber: String, val routingNumber: String) : PaymentMethod()
}
```
**Use Case:** Processing different payment types
**Benefits:** Each payment method has its own data structure, prevents mixing

#### 5. **API Response Handling**
```kotlin
sealed class ApiResponse {
    data class HttpSuccess(val statusCode: Int, val body: String) : ApiResponse()
    data class HttpError(val statusCode: Int, val errorMessage: String) : ApiResponse()
    data class NetworkError(val exception: Throwable) : ApiResponse()
    object Timeout : ApiResponse()
}
```
**Use Case:** Handling different API response scenarios
**Benefits:** Comprehensive error handling, no null checking needed

### 🔸 Sealed Interface Examples

#### 1. **Logger Implementation**
```kotlin
sealed interface Logger {
    fun log(message: String)
    fun error(message: String, throwable: Throwable)
}

class ConsoleLogger : Logger { /* ... */ }
class FileLogger : Logger { /* ... */ }
class RemoteLogger : Logger { /* ... */ }
```
**Use Case:** Pluggable logging implementations
**Benefits:** Implementations can be in different modules, swappable at runtime

#### 2. **Repository Pattern**
```kotlin
sealed interface Repository<T> {
    suspend fun fetchData(id: String): T?
    suspend fun saveData(data: T): Boolean
    suspend fun deleteData(id: String): Boolean
}

class UserRepository : Repository<User> { /* ... */ }
class ProductRepository : Repository<Product> { /* ... */ }
```
**Use Case:** Data access abstraction layer
**Benefits:** Common interface, specific implementations per entity

#### 3. **Permission Requests**
```kotlin
sealed interface PermissionRequest {
    val permissionName: String
    val isGranted: Boolean
    
    data class CameraPermission(override val isGranted: Boolean) : PermissionRequest { /* ... */ }
    data class LocationPermission(override val isGranted: Boolean) : PermissionRequest { /* ... */ }
    // ... more permission types
}
```
**Use Case:** Android runtime permissions handling
**Benefits:** Type-safe permission management, prevents invalid permissions

#### 4. **Authentication Strategy**
```kotlin
sealed interface AuthStrategy {
    fun authenticate(): Boolean
    fun logout()
}

class EmailAuthStrategy : AuthStrategy { /* ... */ }
class GoogleAuthStrategy : AuthStrategy { /* ... */ }
class BiometricAuthStrategy : AuthStrategy { /* ... */ }
```
**Use Case:** Multiple authentication methods
**Benefits:** Swap authentication at runtime, extensible design

#### 5. **Event Architecture**
```kotlin
sealed interface Event {
    val timestamp: Long
    
    data class UserLoggedIn(val userId: String, override val timestamp: Long = ...) : Event
    data class UserLoggedOut(val userId: String, override val timestamp: Long = ...) : Event
    // ... more event types
}
```
**Use Case:** Event-driven architecture
**Benefits:** Structured event flow, timestamp tracking, extensible

## Key Differences: Sealed Class vs Sealed Interface

| Feature | Sealed Class | Sealed Interface |
|---------|-------------|------------------|
| **State** | ✓ Can have state | ✗ No state by default |
| **Constructors** | ✓ Primary constructors | ✗ No constructors |
| **Location** | ✓ Same file/package | ✗ No restriction |
| **Multiple Inheritance** | ✗ Single inheritance | ✓ Implement multiple |
| **Method Implementation** | ✓ Concrete & abstract | ✓ Concrete & abstract |

## When to Use What

### ✅ Use SEALED CLASS when:
- You have a **closed hierarchy** with shared state
- Subclasses need a **primary constructor** with parameters
- You want to restrict subclasses to the **same file/package**
- **Examples:** Result<T>, UI State, Domain Models, Navigation Events

### ✅ Use SEALED INTERFACE when:
- You're defining a **contract/behavior**, not data structure
- Implementations can be added in **different modules/packages**
- You want **plugin-like architecture** or service discovery
- You need **multiple inheritance** (implement multiple interfaces)
- **Examples:** Logger, Repository, EventHandler, Plugin system

## Real-World Examples

### ❌ WRONG: Using Interface for Result
```kotlin
sealed interface Result {
    fun getData(): Any?
    // Can't store the actual data!
}
```
**Problem:** Interfaces can't store state, so Result must be a class

### ✓ CORRECT: Class for Result
```kotlin
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(val exception: Exception) : Result<T>()
}
```
**Benefit:** Sealed class can store data and use generics effectively

---

### ❌ WRONG: Using Class for Logger
```kotlin
sealed class Logger {
    // Can only be in same file!
    // Hard to add implementations
}
```
**Problem:** Using class limits where implementations can be defined

### ✓ CORRECT: Interface for Logger
```kotlin
sealed interface Logger {
    fun log(message: String)
    // Implementations can be anywhere!
}
```
**Benefit:** Sealed interface allows implementations across the codebase

## Technical Details

### Sealed Class Characteristics:
1. **Abstract by nature** - Cannot instantiate directly
2. **Restricts inheritance** - Compiler knows all subclasses
3. **Enables exhaustive when** - No need for else clause
4. **Maintains state** - Can have properties and constructor parameters
5. **Type-safe** - Compile-time type checking

### Sealed Interface Characteristics:
1. **Defines contracts** - Specifies required behavior
2. **No location restriction** - Implementations anywhere
3. **Extensible** - Easy to add new implementations
4. **Multiple inheritance** - Can implement multiple sealed interfaces
5. **No state by default** - Focus on behavior contracts

## Exhaustive When Expressions

One of the most powerful features of sealed classes/interfaces is enabling exhaustive when:

```kotlin
when (result) {
    is Result.Success -> handleSuccess(result.data)
    is Result.Error -> handleError(result.message)
    is Result.Loading -> showProgressBar()
    // No else needed! Compiler knows all types
}
```

This provides:
- **Compile-time safety** - Can't forget a case
- **Refactoring safety** - Adding new types breaks compilation until handled
- **No catch-all bugs** - Can't accidentally use `else` as fallback

## File Structure

```
app/src/main/java/com/example/kotlinsealedkeyword/
├── MainActivity.kt                              # Main UI Activity
└── models/
    ├── SealedClassExamples.kt                  # Result<T>, UIState, NavigationEvent, etc.
    ├── SealedInterfaceExamples.kt              # Logger, Repository, PermissionRequest, etc.
    └── ComparisonAndUseCase.kt                 # Side-by-side comparison & guidelines
```

## Learning Outcomes

After exploring this application, you'll understand:

✅ What sealed classes are and their use cases
✅ What sealed interfaces are and their advantages
✅ Key differences between sealed class and sealed interface
✅ When to use each in real-world scenarios
✅ How exhaustive when expressions improve code safety
✅ Design patterns that leverage sealed types (Result, State, Command)
✅ Best practices for type-safe Kotlin code

## Interactive UI Guide

1. **Sealed Classes Tab:**
   - View definition and key features
   - See 5 practical examples with output
   - Understand Result pattern (most common use case)

2. **Sealed Interfaces Tab:**
   - View definition and key features
   - See 5 practical examples
   - Learn about Logger, Repository, and plugin patterns

3. **Comparison Tab:**
   - Feature-by-feature comparison table
   - When to use each
   - Real-world best practices with code examples
   - Common mistakes and correct approaches

## Compilation & Running

The application compiles without errors and is fully functional. All Kotlin sealed types are properly defined and demonstrated with practical examples.

### Dependencies Used:
- Jetpack Compose (UI)
- Material3 (Design System)
- Kotlin (Language features)

## Further Exploration

This application can be extended by:

1. Adding interactive examples where users can test different sealed types
2. Creating code snippets that can be copied
3. Adding animations for state transitions
4. Creating custom sealed types for your own use cases
5. Building a pattern library around these concepts
