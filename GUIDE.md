# SEALED CLASSES & SEALED INTERFACES - COMPREHENSIVE GUIDE

## Table of Contents
1. [Introduction](#introduction)
2. [Sealed Classes](#sealed-classes)
3. [Sealed Interfaces](#sealed-interfaces)
4. [Comparison](#comparison)
5. [Design Patterns](#design-patterns)
6. [Best Practices](#best-practices)
7. [Common Pitfalls](#common-pitfalls)

---

## Introduction

Sealed types in Kotlin are a powerful feature for creating **restricted hierarchies** of classes and interfaces. They provide compile-time safety and enable exhaustive `when` expressions, preventing common runtime errors.

### Why Sealed Types Matter

In traditional OOP:
```kotlin
// ❌ PROBLEM: Can't guarantee all cases are handled
open class Result<T>
// Someone could create UnexpectedResult(T)
// Your when expression might miss it
```

With sealed types:
```kotlin
// ✓ SOLUTION: Compiler knows all possible subtypes
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(val exception: Exception) : Result<T>()
}
// No subclasses can be created outside this definition
```

---

## Sealed Classes

### Definition
A sealed class is an abstract class used to restrict the inheritance hierarchy. It can be subclassed only within the same package/file.

### Syntax
```kotlin
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(val exception: Exception) : Result<T>()
    class Loading<T> : Result<T>()
}
```

### Key Characteristics

| Aspect | Detail |
|--------|--------|
| **Instantiation** | Cannot instantiate directly (`Result()` → Compiler error) |
| **State** | Can have properties and maintain state |
| **Constructor** | Can have primary constructor with parameters |
| **Visibility** | Subclasses in same file (Kotlin 1.0-1.0.x) or same package (Kotlin 1.1+) |
| **Inheritance** | Single inheritance only |
| **Methods** | Can have abstract and concrete methods |
| **Properties** | Can have abstract and concrete properties |

### Real-World Applications

#### 1. **Result Type** (Functional Programming)
```kotlin
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Failure<T>(val error: Throwable) : Result<T>()
    
    inline fun <R> map(f: (T) -> R): Result<R> = when (this) {
        is Success -> Success(f(this.data))
        is Failure -> Failure(this.error)
    }
}

// Usage
val result: Result<Int> = Result.Success(42)
result.map { it * 2 } // Result.Success(84)
```

**Advantages:**
- No null returns
- No exception throwing
- Forces handling of error cases
- Enables chaining operations

#### 2. **State Management**
```kotlin
sealed class ViewState {
    object Loading : ViewState()
    data class Loaded(val data: List<Item>) : ViewState()
    data class Error(val message: String) : ViewState()
}

class MyViewModel : ViewModel() {
    val state: StateFlow<ViewState> = MutableStateFlow(ViewState.Loading)
    
    fun updateState() {
        // Compiler ensures all cases handled
        when (state.value) {
            is ViewState.Loading -> showProgressBar()
            is ViewState.Loaded -> showContent()
            is ViewState.Error -> showError()
        }
    }
}
```

**Advantages:**
- Single source of truth for UI state
- Prevents inconsistent states
- Type-safe state transitions

#### 3. **Domain Models**
```kotlin
sealed class Animal(val name: String) {
    data class Dog(val dogName: String, val breed: String) : Animal(dogName)
    data class Cat(val catName: String, val color: String) : Animal(catName)
    data class Bird(val birdName: String, val canFly: Boolean) : Animal(birdName)
}

fun describe(animal: Animal): String = when (animal) {
    is Animal.Dog -> "Dog: ${animal.breed}"
    is Animal.Cat -> "Cat: ${animal.color}"
    is Animal.Bird -> if (animal.canFly) "Flying bird" else "Flightless bird"
}
```

#### 4. **Type-Safe Collections**
```kotlin
sealed class Item {
    data class Text(val value: String) : Item()
    data class Number(val value: Int) : Item()
    data class Boolean(val value: kotlin.Boolean) : Item()
}

fun processItems(items: List<Item>) {
    items.forEach { item ->
        when (item) {
            is Item.Text -> println("Text: ${item.value}")
            is Item.Number -> println("Number: ${item.value}")
            is Item.Boolean -> println("Boolean: ${item.value}")
        }
    }
}
```

#### 5. **Command Pattern**
```kotlin
sealed class UICommand {
    object ShowLoading : UICommand()
    data class ShowContent(val data: String) : UICommand()
    data class ShowError(val error: String) : UICommand()
}

fun executeCommand(command: UICommand) {
    when (command) {
        is UICommand.ShowLoading -> { /* show UI */ }
        is UICommand.ShowContent -> { /* display content */ }
        is UICommand.ShowError -> { /* show error */ }
    }
}
```

---

## Sealed Interfaces

### Definition
A sealed interface restricts interface implementation to a predefined set of classes. Unlike sealed classes, implementations can be in different files/packages.

### Syntax
```kotlin
sealed interface Logger {
    fun log(message: String)
    fun error(message: String, throwable: Throwable)
}

// Can be in different files/packages
class ConsoleLogger : Logger { /* ... */ }
class FileLogger : Logger { /* ... */ }
```

### Key Characteristics

| Aspect | Detail |
|--------|--------|
| **Instantiation** | Cannot instantiate directly (`Logger()` → Compiler error) |
| **State** | No state by default (can have abstract properties) |
| **Constructor** | No constructors allowed |
| **Visibility** | Implementations anywhere (Kotlin 1.1+) |
| **Inheritance** | Multiple inheritance possible |
| **Methods** | Can have abstract and concrete methods |
| **Properties** | Can have abstract properties |
| **Scope** | Greater flexibility in where implementations are defined |

### Real-World Applications

#### 1. **Dependency Injection**
```kotlin
sealed interface Repository<T> {
    fun fetchAll(): List<T>
    fun fetch(id: String): T?
    fun save(item: T): Boolean
}

// Different implementations in different modules
class InMemoryRepository : Repository<User> { /* ... */ }
class DatabaseRepository : Repository<User> { /* ... */ }
class RemoteRepository : Repository<User> { /* ... */ }

// Inject at runtime
val repo: Repository<User> = when (environment) {
    "development" -> InMemoryRepository()
    "production" -> DatabaseRepository()
    else -> RemoteRepository()
}
```

**Advantages:**
- Loose coupling
- Easy testing (mock implementations)
- Strategy pattern built-in
- Flexible dependency management

#### 2. **Plugin System**
```kotlin
sealed interface Plugin {
    fun initialize()
    fun execute(context: Map<String, Any>): String
    fun cleanup()
}

// Discover and load plugins from different locations
class PluginManager {
    private val plugins = mutableListOf<Plugin>()
    
    fun loadPlugins(directory: String) {
        // Dynamically discover and load plugins
        File(directory).listFiles()?.forEach { jar ->
            plugins.add(loadPluginFromJar(jar))
        }
    }
    
    fun executeAll(context: Map<String, Any>) {
        plugins.forEach { plugin ->
            plugin.initialize()
            plugin.execute(context)
            plugin.cleanup()
        }
    }
}
```

#### 3. **Strategy Pattern**
```kotlin
sealed interface PaymentProcessor {
    fun process(amount: Double): Boolean
    fun refund(transactionId: String): Boolean
}

class CreditCardProcessor : PaymentProcessor { /* ... */ }
class PayPalProcessor : PaymentProcessor { /* ... */ }
class ApplePayProcessor : PaymentProcessor { /* ... */ }

class PaymentService(private val processor: PaymentProcessor) {
    fun pay(amount: Double): Boolean = processor.process(amount)
}

// Usage
val service = PaymentService(CreditCardProcessor())
service.pay(99.99)
```

#### 4. **Event Handlers**
```kotlin
sealed interface EventHandler<in E : Event> {
    fun handle(event: E)
    fun supports(event: Event): Boolean
}

class UserEventHandler : EventHandler<UserEvent> {
    override fun handle(event: UserEvent) { /* ... */ }
    override fun supports(event: Event) = event is UserEvent
}

class OrderEventHandler : EventHandler<OrderEvent> {
    override fun handle(event: OrderEvent) { /* ... */ }
    override fun supports(event: Event) = event is OrderEvent
}

// Event dispatcher
class EventDispatcher {
    private val handlers = mutableListOf<EventHandler<*>>()
    
    fun dispatch(event: Event) {
        handlers.forEach { handler ->
            if (handler.supports(event)) {
                @Suppress("UNCHECKED_CAST")
                (handler as EventHandler<Event>).handle(event)
            }
        }
    }
}
```

#### 5. **Data Source Abstraction**
```kotlin
sealed interface DataSource<T> {
    suspend fun fetch(id: String): T?
    suspend fun save(item: T): Boolean
}

class CacheDataSource<T> : DataSource<T> { /* ... */ }
class NetworkDataSource<T> : DataSource<T> { /* ... */ }
class DatabaseDataSource<T> : DataSource<T> { /* ... */ }

// Repository with multiple sources
class RepositoryImpl<T>(
    private val cache: DataSource<T>,
    private val network: DataSource<T>,
    private val database: DataSource<T>
) : Repository<T> {
    override suspend fun fetch(id: String): T? {
        return cache.fetch(id) 
            ?: network.fetch(id)?.also { cache.save(it) }
            ?: database.fetch(id)
    }
}
```

---

## Comparison

### Feature Comparison Table

```
┌──────────────────────┬──────────────────────┬──────────────────────┐
│      Feature         │   Sealed Class       │  Sealed Interface    │
├──────────────────────┼──────────────────────┼──────────────────────┤
│ State/Properties     │ ✓ Can have state     │ ✗ No state by default│
│ Constructors         │ ✓ Has constructors   │ ✗ No constructors    │
│ Location Restriction │ ✓ Same file/package  │ ✗ No restriction     │
│ Multiple Inheritance │ ✗ Single only        │ ✓ Multiple possible  │
│ Concreteness         │ ✗ Abstract by nature │ ✓ Can be abstract    │
│ Method Bodies        │ ✓ Concrete + abstract│ ✓ Concrete + abstract│
│ Exhaustiveness       │ ✓ Enables in when    │ ✓ Enables in when    │
│ Visibility           │ ✓ More restricted    │ ✓ More flexible      │
│ Polymorphism Scope   │ Limited (same pkg)   │ Unlimited (project)  │
│ Testing Mocks        │ Harder to mock       │ Easy to mock         │
│ Refactoring Safety   │ ✓ Compiler checks    │ ✓ Compiler checks    │
│ Runtime Plugins      │ ✗ Not possible       │ ✓ Possible           │
└──────────────────────┴──────────────────────┴──────────────────────┘
```

### Decision Matrix

```
Choose SEALED CLASS if:
├─ You have related types that form a closed hierarchy
├─ You need to store STATE or DATA
├─ Subclasses need CONSTRUCTOR PARAMETERS
├─ You want COVARIANCE/CONTRAVARIANCE with generics
├─ You need INITIALIZATION LOGIC
└─ Examples: Result<T>, State, DTO, Domain Model

Choose SEALED INTERFACE if:
├─ You're defining a BEHAVIOR CONTRACT
├─ Implementations are in DIFFERENT MODULES
├─ You need MULTIPLE INHERITANCE
├─ You're building a PLUGIN ARCHITECTURE
├─ You want DEPENDENCY INJECTION
└─ Examples: Logger, Repository, Service, Handler
```

---

## Design Patterns

### 1. Railway-Oriented Programming
```kotlin
sealed class Result<T> {
    data class Success<T>(val value: T) : Result<T>()
    data class Failure<T>(val error: String) : Result<T>()
    
    inline fun <R> andThen(f: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> f(this.value)
        is Failure -> Failure(this.error)
    }
    
    inline fun <R> map(f: (T) -> R): Result<R> = when (this) {
        is Success -> Success(f(this.value))
        is Failure -> Failure(this.error)
    }
}

// Usage
fun validateEmail(email: String): Result<String> =
    if (email.contains("@")) Result.Success(email) 
    else Result.Failure("Invalid email")

fun saveUser(email: String): Result<User> =
    Result.Success(User(email))

// Chain operations
val result = validateEmail("user@example.com")
    .andThen { saveUser(it) }
    .map { it.id }
```

### 2. Builder with Sealed States
```kotlin
sealed class DatabaseConfig {
    object Empty : DatabaseConfig()
    data class Building(val props: MutableMap<String, String>) : DatabaseConfig()
    data class Ready(val props: Map<String, String>) : DatabaseConfig()
}

class ConfigBuilder {
    private var config: DatabaseConfig = DatabaseConfig.Empty
    
    fun host(value: String) = apply {
        val props = (config as? DatabaseConfig.Building)?.props ?: mutableMapOf()
        config = DatabaseConfig.Building(props.apply { this["host"] = value })
    }
    
    fun port(value: Int) = apply {
        val props = (config as? DatabaseConfig.Building)?.props ?: mutableMapOf()
        config = DatabaseConfig.Building(props.apply { this["port"] = value.toString() })
    }
    
    fun build(): Map<String, String> {
        return when (config) {
            is DatabaseConfig.Ready -> (config as DatabaseConfig.Ready).props
            is DatabaseConfig.Building -> (config as DatabaseConfig.Building).props
            is DatabaseConfig.Empty -> emptyMap()
        }
    }
}
```

### 3. Command Pattern with Sealed Classes
```kotlin
sealed class Command<out T> {
    data class Create<T>(val item: T) : Command<T>()
    data class Read<T>(val id: String) : Command<T>()
    data class Update<T>(val id: String, val item: T) : Command<T>()
    data class Delete<T>(val id: String) : Command<T>()
}

class CommandExecutor<T> {
    fun execute(command: Command<T>): String = when (command) {
        is Command.Create -> "Creating item: ${command.item}"
        is Command.Read -> "Reading item: ${command.id}"
        is Command.Update -> "Updating item: ${command.id}"
        is Command.Delete -> "Deleting item: ${command.id}"
    }
}
```

### 4. Observer Pattern with Sealed Events
```kotlin
sealed class Event {
    data class OnSuccess(val data: String) : Event()
    data class OnError(val exception: Throwable) : Event()
    object OnComplete : Event()
}

class EventBus {
    private val listeners = mutableListOf<(Event) -> Unit>()
    
    fun subscribe(listener: (Event) -> Unit) {
        listeners.add(listener)
    }
    
    fun emit(event: Event) {
        listeners.forEach { it(event) }
    }
}

// Usage
val bus = EventBus()
bus.subscribe { event ->
    when (event) {
        is Event.OnSuccess -> println("Success: ${event.data}")
        is Event.OnError -> println("Error: ${event.exception}")
        Event.OnComplete -> println("Complete")
    }
}
```

### 5. State Machine
```kotlin
sealed class State {
    object Idle : State()
    object Loading : State()
    data class Success(val data: String) : State()
    data class Error(val message: String) : State()
}

sealed class Event {
    object Start : Event()
    data class Loaded(val data: String) : Event()
    data class Failed(val error: String) : Event()
    object Reset : Event()
}

class StateMachine {
    var state: State = State.Idle
    
    fun handle(event: Event) {
        state = when {
            state is State.Idle && event is Event.Start -> State.Loading
            state is State.Loading && event is Event.Loaded -> State.Success(event.data)
            state is State.Loading && event is Event.Failed -> State.Error(event.error)
            event is Event.Reset -> State.Idle
            else -> state // No transition
        }
    }
}
```

---

## Best Practices

### ✅ DO's

1. **Use Sealed Classes for Data Hierarchies**
   ```kotlin
   sealed class HttpResponse<T> {
       data class Success<T>(val code: Int, val body: T) : HttpResponse<T>()
       data class Error<T>(val code: Int, val message: String) : HttpResponse<T>()
   }
   ```

2. **Use Sealed Interfaces for Behaviors**
   ```kotlin
   sealed interface Repository<T> {
       suspend fun save(item: T): Boolean
       suspend fun delete(id: String): Boolean
   }
   ```

3. **Make Subclasses Data Classes When Appropriate**
   ```kotlin
   sealed class Result<T> {
       data class Success<T>(val data: T) : Result<T>()  // Good
       data class Error<T>(val exception: Exception) : Result<T>()  // Good
   }
   ```

4. **Use Exhaustive When Expressions**
   ```kotlin
   val result: Result<String> = // ...
   val message = when (result) {
       is Result.Success -> result.data
       is Result.Error -> "Error: ${result.exception.message}"
   }
   ```

5. **Leverage Type Narrowing**
   ```kotlin
   when (value) {
       is Result.Success -> {
           // value is now known to be Result.Success<T>
           println(value.data)  // No casting needed
       }
   }
   ```

### ❌ DON'Ts

1. **Don't Use Sealed Classes When You Need Multiple Inheritance**
   ```kotlin
   // ❌ WRONG
   sealed class Drawable
   sealed class Clickable
   // Can't implement both in a sealed class
   
   // ✓ RIGHT
   sealed interface Drawable
   sealed interface Clickable
   class Button : Drawable, Clickable
   ```

2. **Don't Store Excessive State in Sealed Classes**
   ```kotlin
   // ❌ WRONG
   sealed class Result<T> {
       open var attempts = 0
       open var retryDelay = 1000L
       // Too much state
   }
   
   // ✓ RIGHT
   sealed class Result<T> {
       data class Success<T>(val data: T) : Result<T>()
       data class Error<T>(val exception: Exception) : Result<T>()
   }
   ```

3. **Don't Force Everything into Sealed Classes**
   ```kotlin
   // ❌ WRONG - Not all types need sealed
   sealed class Config {
       data class DatabaseConfig(...) : Config()
       data class NetworkConfig(...) : Config()
       data class LoggingConfig(...) : Config()
   }
   
   // ✓ RIGHT
   data class DatabaseConfig(...)
   data class NetworkConfig(...)
   data class LoggingConfig(...)
   ```

4. **Don't Forget to Handle All Cases**
   ```kotlin
   // ❌ WRONG
   val result: Result<String> = // ...
   val message = when (result) {
       is Result.Success -> result.data
       // Missing Error case! Compilation fails
   }
   
   // ✓ RIGHT
   val message = when (result) {
       is Result.Success -> result.data
       is Result.Error -> "Error occurred"
   }
   ```

5. **Don't Use When with Else for Sealed Types**
   ```kotlin
   // ❌ WRONG - Defeats the purpose
   when (sealed_value) {
       is Type1 -> { }
       is Type2 -> { }
       else -> { }  // Hides missing cases
   }
   
   // ✓ RIGHT
   when (sealed_value) {
       is Type1 -> { }
       is Type2 -> { }  // Must handle all
   }
   ```

---

## Common Pitfalls

### 1. **Trying to Instantiate Directly**
```kotlin
sealed class Result<T>
val result = Result<String>()  // ❌ Compiler Error!

// Solution: Use subclass
val result = Result.Success("value")  // ✓
```

### 2. **Missing Cases in When**
```kotlin
sealed class Status { object Loading : Status(); object Complete : Status() }

when (status) {  // ❌ Compiler Error: not exhaustive
    is Status.Loading -> { }
}

// Solution: Handle all
when (status) {
    is Status.Loading -> { }
    is Status.Complete -> { }  // ✓
}
```

### 3. **Subclassing Sealed Class from Different Package**
```kotlin
// In package A
sealed class Animal

// In package B
class Dog : Animal()  // ❌ Compiler Error!

// Solution: Define in same file/package
sealed class Animal {
    class Dog : Animal()  // ✓
}
```

### 4. **Incorrect Generic Variance**
```kotlin
// ❌ WRONG
sealed class Result<T> {
    data class Success<out T>(val data: T) : Result<T>()  // Covariance mismatch
}

// ✓ RIGHT
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
}
```

### 5. **Over-Complicating Simple Hierarchies**
```kotlin
// ❌ WRONG - Unnecessary sealed class
sealed class Boolean {
    object True : Boolean()
    object False : Boolean()
}

// ✓ RIGHT - Use built-in boolean
val flag: kotlin.Boolean = true
```

---

## Summary Table

| Scenario | Use | Example |
|----------|-----|---------|
| Async result handling | Sealed Class | `Result<T>` |
| UI state management | Sealed Class | `ViewState` |
| Type-safe navigation | Sealed Class | `NavigationEvent` |
| Logging abstraction | Sealed Interface | `Logger` |
| Repository pattern | Sealed Interface | `Repository<T>` |
| Plugin system | Sealed Interface | `Plugin` |
| Payment processing | Sealed Class | `PaymentMethod` |
| Event bus | Sealed Interface | `EventHandler` |
| Domain models | Sealed Class | `Animal`, `Shape` |
| Strategy pattern | Sealed Interface | `Strategy` |

---

## Further Reading

- [Kotlin Official Documentation](https://kotlinlang.org/docs/sealed-classes.html)
- [Railway-Oriented Programming](https://fsharpforfunandprofit.com/posts/recipe-part2/)
- [Type-Driven Development in Kotlin](https://www.youtube.com/results?search_query=kotlin+sealed+types)
- [Functional Error Handling in Kotlin](https://arrow-kt.io/)
