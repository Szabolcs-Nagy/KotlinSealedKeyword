package com.example.kotlinsealedkeyword.models

/**
 * SEALED INTERFACES EXAMPLES
 *
 * Sealed interfaces are similar to sealed classes but provide more flexibility:
 * - Cannot be instantiated directly
 * - Can have abstract methods and properties
 * - Subclasses can be defined anywhere (not just same file/package in Kotlin 1.0+)
 * - Can extend other interfaces
 * - Better for composition and multiple inheritance scenarios
 * - Great when you need different implementations at different locations
 */

// ============ EXAMPLE 1: Logger Implementation (Common Sealed Interface Use Case) ============
sealed interface Logger {
    fun log(message: String)
    fun error(message: String, throwable: Throwable)
}

class ConsoleLogger : Logger {
    override fun log(message: String) {
        println("[CONSOLE] $message")
    }

    override fun error(message: String, throwable: Throwable) {
        println("[CONSOLE ERROR] $message: ${throwable.message}")
    }
}

class FileLogger : Logger {
    override fun log(message: String) {
        // In real app, write to file
        println("[FILE] $message")
    }

    override fun error(message: String, throwable: Throwable) {
        println("[FILE ERROR] $message: ${throwable.message}")
    }
}

class RemoteLogger : Logger {
    override fun log(message: String) {
        // Send to remote server
        println("[REMOTE] $message")
    }

    override fun error(message: String, throwable: Throwable) {
        // Send to remote error tracking
        println("[REMOTE ERROR] $message: ${throwable.message}")
    }
}

// ============ EXAMPLE 2: Repository Pattern (Data Access Layer) ============
sealed interface Repository<T> {
    suspend fun fetchData(id: String): T?
    suspend fun saveData(data: T): Boolean
    suspend fun deleteData(id: String): Boolean
}

class UserRepository : Repository<String> {
    override suspend fun fetchData(id: String): String? {
        return "User($id)"
    }

    override suspend fun saveData(data: String): Boolean {
        return true
    }

    override suspend fun deleteData(id: String): Boolean {
        return true
    }
}

class ProductRepository : Repository<String> {
    override suspend fun fetchData(id: String): String? {
        return "Product($id)"
    }

    override suspend fun saveData(data: String): Boolean {
        return true
    }

    override suspend fun deleteData(id: String): Boolean {
        return true
    }
}

// ============ EXAMPLE 3: Permission Request Types ============
sealed interface PermissionRequest {
    val permissionName: String
    val isGranted: Boolean

    data class CameraPermission(override val isGranted: Boolean) : PermissionRequest {
        override val permissionName: String = "android.permission.CAMERA"
    }

    data class LocationPermission(override val isGranted: Boolean) : PermissionRequest {
        override val permissionName: String = "android.permission.ACCESS_FINE_LOCATION"
    }

    data class StoragePermission(override val isGranted: Boolean) : PermissionRequest {
        override val permissionName: String = "android.permission.READ_EXTERNAL_STORAGE"
    }

    data class NotificationPermission(override val isGranted: Boolean) : PermissionRequest {
        override val permissionName: String = "android.permission.POST_NOTIFICATIONS"
    }
}

fun handlePermissionRequest(request: PermissionRequest): String = when (request) {
    is PermissionRequest.CameraPermission -> {
        if (request.isGranted) "Camera permission granted" else "Camera permission denied"
    }
    is PermissionRequest.LocationPermission -> {
        if (request.isGranted) "Location permission granted" else "Location permission denied"
    }
    is PermissionRequest.StoragePermission -> {
        if (request.isGranted) "Storage permission granted" else "Storage permission denied"
    }
    is PermissionRequest.NotificationPermission -> {
        if (request.isGranted) "Notification permission granted" else "Notification permission denied"
    }
}

// ============ EXAMPLE 4: Authentication Strategy ============
sealed interface AuthStrategy {
    fun authenticate(): Boolean
    fun logout()
}

class EmailAuthStrategy : AuthStrategy {
    override fun authenticate(): Boolean {
        println("Authenticating with email...")
        return true
    }

    override fun logout() {
        println("Logged out from email auth")
    }
}

class GoogleAuthStrategy : AuthStrategy {
    override fun authenticate(): Boolean {
        println("Authenticating with Google...")
        return true
    }

    override fun logout() {
        println("Logged out from Google auth")
    }
}

class BiometricAuthStrategy : AuthStrategy {
    override fun authenticate(): Boolean {
        println("Authenticating with biometrics...")
        return true
    }

    override fun logout() {
        println("Logged out from biometric auth")
    }
}

// ============ EXAMPLE 5: Event Bus Architecture ============
sealed interface Event {
    val timestamp: Long

    data class UserLoggedIn(val userId: String, override val timestamp: Long = System.currentTimeMillis()) : Event
    data class UserLoggedOut(val userId: String, override val timestamp: Long = System.currentTimeMillis()) : Event
    data class DataUpdated(val dataId: String, override val timestamp: Long = System.currentTimeMillis()) : Event
    data class ErrorOccurred(val error: String, override val timestamp: Long = System.currentTimeMillis()) : Event
}

fun processEvent(event: Event): String = when (event) {
    is Event.UserLoggedIn -> "User ${event.userId} logged in at ${event.timestamp}"
    is Event.UserLoggedOut -> "User ${event.userId} logged out at ${event.timestamp}"
    is Event.DataUpdated -> "Data ${event.dataId} updated at ${event.timestamp}"
    is Event.ErrorOccurred -> "Error occurred: ${event.error} at ${event.timestamp}"
}

