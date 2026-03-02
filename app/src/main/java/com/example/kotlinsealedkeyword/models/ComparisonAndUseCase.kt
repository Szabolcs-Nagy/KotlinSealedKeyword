package com.example.kotlinsealedkeyword.models

/**
 * SEALED CLASS vs SEALED INTERFACE - COMPARISON & USE CASES
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │ SEALED CLASS                      │ SEALED INTERFACE            │
 * ├─────────────────────────────────────────────────────────────────┤
 * │ Restriction: Subclasses only in   │ Restriction: No location    │
 * │ same file/package (Kotlin 1.0)    │ restriction (Kotlin 1.1+)   │
 * │                                   │                             │
 * │ State: Can have state (variables) │ State: No state by default  │
 * │                                   │ (but can via abstract props)│
 * │                                   │                             │
 * │ Constructors: Can have            │ Constructors: Cannot have   │
 * │ constructors with parameters      │ constructors                │
 * │                                   │                             │
 * │ Multiple Inheritance: No          │ Multiple Inheritance: Yes   │
 * │                                   │ (implement multiple)        │
 * │                                   │                             │
 * │ Visibility: Can be protected,     │ Visibility: Subclasses can │
 * │ internal, public                  │ be in different modules     │
 * │                                   │                             │
 * │ Methods: Can have concrete impl   │ Methods: Can have concrete  │
 * │ and abstract methods              │ impl and abstract methods   │
 * │                                   │                             │
 * │ Primary Constructor: Required     │ Primary Constructor: Not    │
 * │ for state initialization          │ used (no state allowed)     │
 * └─────────────────────────────────────────────────────────────────┘
 */

// ============ USE CASE 1: SEALED CLASS ============
// When you need to manage STATE and data structure
// Example: Domain model representing different view states

sealed class ViewState {
    // State is encapsulated in sealed class
    data class DisplayContent(val title: String, val body: String) : ViewState()
    data class ShowError(val errorCode: Int, val message: String) : ViewState()
    object Loading : ViewState()
}

// ============ USE CASE 2: SEALED INTERFACE ============
// When you need BEHAVIOR and contract across multiple implementations
// Example: Different logger implementations in different packages

sealed interface DataProcessor {
    fun process(data: String): String
}

// Can be implemented in different files/packages
class JsonProcessor : DataProcessor {
    override fun process(data: String): String = "Processing as JSON: $data"
}

class XmlProcessor : DataProcessor {
    override fun process(data: String): String = "Processing as XML: $data"
}

// ============ USE CASE 3: SEALED CLASS - Complex Domain Model ============
// When you have a hierarchy with shared properties and behavior

sealed class Animal(val name: String, val age: Int) {
    abstract fun makeSound(): String

    data class Dog(val dogName: String, val dogAge: Int, val breed: String) : Animal(dogName, dogAge) {
        override fun makeSound(): String = "Woof!"
    }

    data class Cat(val catName: String, val catAge: Int, val color: String) : Animal(catName, catAge) {
        override fun makeSound(): String = "Meow!"
    }

    data class Bird(val birdName: String, val birdAge: Int, val canFly: Boolean) : Animal(birdName, birdAge) {
        override fun makeSound(): String = "Tweet!"
    }
}

// ============ USE CASE 4: SEALED INTERFACE - Plugin System ============
// When you want implementations to be discovered/added in different modules

sealed interface Plugin {
    fun initialize()
    fun execute(context: String): String
    fun cleanup()
}

class AnalyticsPlugin : Plugin {
    override fun initialize() {
        println("Analytics Plugin initialized")
    }

    override fun execute(context: String): String {
        return "Tracking: $context"
    }

    override fun cleanup() {
        println("Analytics Plugin cleaned up")
    }
}

class CrashReportingPlugin : Plugin {
    override fun initialize() {
        println("Crash Reporting Plugin initialized")
    }

    override fun execute(context: String): String {
        return "Monitoring: $context"
    }

    override fun cleanup() {
        println("Crash Reporting Plugin cleaned up")
    }
}

// ============ USE CASE 5: SEALED CLASS - Result Type (Better than sealed interface here) ============
// When you need to return different results with potentially different data

sealed class Operation<T> {
    data class Started<T>(val startTime: Long = System.currentTimeMillis()) : Operation<T>()
    data class InProgress<T>(val progress: Int) : Operation<T>()
    data class Success<T>(val result: T, val duration: Long) : Operation<T>()
    data class Failed<T>(val error: Exception) : Operation<T>()
}

// ============ USE CASE 6: SEALED INTERFACE - Multiple Inheritance ============
// When a class needs to implement multiple sealed contracts

sealed interface Drawable {
    fun draw()
}

sealed interface Clickable {
    fun onClick()
}

class Button : Drawable, Clickable {
    override fun draw() {
        println("Drawing button")
    }

    override fun onClick() {
        println("Button clicked")
    }
}

// ============ DECISION HELPER ============

object SealedDecisionGuide {
    val guidance = """
        ╔══════════════════════════════════════════════════════════════════════════════════╗
        ║                    WHEN TO USE SEALED CLASS vs INTERFACE                         ║
        ╠══════════════════════════════════════════════════════════════════════════════════╣
        ║                                                                                  ║
        ║ USE SEALED CLASS when:                                                          ║
        ║ ✓ You have a closed hierarchy with shared STATE/PROPERTIES                      ║
        ║ ✓ Subclasses need a PRIMARY CONSTRUCTOR with parameters                         ║
        ║ ✓ You want to restrict subclasses to the same file/package                      ║
        ║ ✓ Examples: Result<T>, UI State, Domain Models, View States                     ║
        ║ ✓ You need exhaustive when() statements with type safety                        ║
        ║                                                                                  ║
        ║ USE SEALED INTERFACE when:                                                      ║
        ║ ✓ You're defining a CONTRACT/BEHAVIOR, not data structure                       ║
        ║ ✓ Implementations can be added in different modules/packages                    ║
        ║ ✓ You want PLUGIN-LIKE architecture or service discovery                        ║
        ║ ✓ You need MULTIPLE INHERITANCE (implement multiple interfaces)                 ║
        ║ ✓ Examples: Logger, Repository, EventHandler, Plugin system                     ║
        ║ ✓ Implementations are strategic/interchangeable                                 ║
        ║                                                                                  ║
        ║ REAL-WORLD EXAMPLES:                                                            ║
        ║                                                                                  ║
        ║ ✓ USE CLASS:     Result<T>, LiveData State, Navigation Events                  ║
        ║ ✓ USE INTERFACE: Logger, Repository, ViewModel, Event Dispatcher               ║
        ║                                                                                  ║
        ╚══════════════════════════════════════════════════════════════════════════════════╝
    """

    fun printGuide() {
        println(guidance)
    }
}

