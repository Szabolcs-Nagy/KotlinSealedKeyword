package com.example.kotlinsealedkeyword.models

/**
 * SEALED CLASSES EXAMPLES
 *
 * A sealed class is used to restrict class inheritance to a predefined set of subclasses.
 * It combines aspects of abstract classes and enums.
 *
 * Key characteristics:
 * - Cannot be instantiated directly
 * - Can have constructors with properties
 * - Can have state (variables)
 * - Can have method implementations
 * - Subclasses must be defined in the same package/file
 * - Compiler knows all possible subclasses (exhaustive when expressions)
 */

// ============ EXAMPLE 1: Result Handling (Most Common Use Case) ============
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(val exception: Exception, val message: String) : Result<T>()
    class Loading<T> : Result<T>()
}

// Usage of Result sealed class
fun <T> handleResult(result: Result<T>): String = when (result) {
    is Result.Success -> "Success: ${result.data}"
    is Result.Error -> "Error: ${result.message}"
    is Result.Loading -> "Loading..."
    // No else needed - compiler knows all types
}

// ============ EXAMPLE 2: UI State Management ============
sealed class UIState {
    object Initial : UIState()
    object Loading : UIState()
    data class Success(val content: String) : UIState()
    data class Error(val message: String) : UIState()
}

// ============ EXAMPLE 3: Navigation Events ============
sealed class NavigationEvent {
    data class NavigateTo(val route: String) : NavigationEvent()
    object NavigateBack : NavigationEvent()
    data class NavigateWithData(val route: String, val data: String) : NavigationEvent()
}

// ============ EXAMPLE 4: Payment Processing ============
sealed class PaymentMethod {
    data class CreditCard(val cardNumber: String, val cvv: String) : PaymentMethod()
    data class PayPal(val email: String) : PaymentMethod()
    data class ApplePay(val tokenId: String) : PaymentMethod()
    data class BankTransfer(val accountNumber: String, val routingNumber: String) : PaymentMethod()
}

fun processPayment(method: PaymentMethod): String = when (method) {
    is PaymentMethod.CreditCard -> "Processing credit card: ${method.cardNumber.takeLast(4)}"
    is PaymentMethod.PayPal -> "Processing PayPal: ${method.email}"
    is PaymentMethod.ApplePay -> "Processing Apple Pay"
    is PaymentMethod.BankTransfer -> "Processing bank transfer"
}

// ============ EXAMPLE 5: API Response Handling ============
sealed class ApiResponse {
    data class HttpSuccess(val statusCode: Int, val body: String) : ApiResponse()
    data class HttpError(val statusCode: Int, val errorMessage: String) : ApiResponse()
    data class NetworkError(val exception: Throwable) : ApiResponse()
    object Timeout : ApiResponse()
}

fun handleApiResponse(response: ApiResponse): String = when (response) {
    is ApiResponse.HttpSuccess -> "Success [${response.statusCode}]: ${response.body}"
    is ApiResponse.HttpError -> "HTTP Error [${response.statusCode}]: ${response.errorMessage}"
    is ApiResponse.NetworkError -> "Network error: ${response.exception.message}"
    ApiResponse.Timeout -> "Request timeout"
}

