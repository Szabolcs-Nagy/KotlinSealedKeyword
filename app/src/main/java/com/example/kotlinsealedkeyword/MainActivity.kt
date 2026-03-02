package com.example.kotlinsealedkeyword

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinsealedkeyword.models.ApiResponse
import com.example.kotlinsealedkeyword.models.Event
import com.example.kotlinsealedkeyword.models.Logger
import com.example.kotlinsealedkeyword.models.NavigationEvent
import com.example.kotlinsealedkeyword.models.PaymentMethod
import com.example.kotlinsealedkeyword.models.PermissionRequest
import com.example.kotlinsealedkeyword.models.Result
import com.example.kotlinsealedkeyword.models.UIState
import com.example.kotlinsealedkeyword.models.ConsoleLogger
import com.example.kotlinsealedkeyword.models.handleApiResponse
import com.example.kotlinsealedkeyword.models.handlePermissionRequest
import com.example.kotlinsealedkeyword.models.handleResult
import com.example.kotlinsealedkeyword.models.processEvent
import com.example.kotlinsealedkeyword.models.processPayment
import com.example.kotlinsealedkeyword.ui.theme.KotlinSealedKeywordTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinSealedKeywordTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val selectedTab = remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp)
        ) {
            Text(
                text = "Sealed Classes & Interfaces",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Tab Row
        TabRow(
            selectedTabIndex = selectedTab.intValue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = selectedTab.intValue == 0,
                onClick = { selectedTab.intValue = 0 },
                text = { Text("Sealed Classes") }
            )
            Tab(
                selected = selectedTab.intValue == 1,
                onClick = { selectedTab.intValue = 1 },
                text = { Text("Sealed Interfaces") }
            )
            Tab(
                selected = selectedTab.intValue == 2,
                onClick = { selectedTab.intValue = 2 },
                text = { Text("Comparison") }
            )
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (selectedTab.intValue) {
                0 -> SealedClassExamplesScreen()
                1 -> SealedInterfaceExamplesScreen()
                2 -> ComparisonScreen()
            }
        }
    }
}

@Composable
fun SealedClassExamplesScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Definition Card
        InfoCard(
            title = "What is a Sealed Class?",
            content = """
                A sealed class restricts class inheritance to a predefined set of subclasses.
                
                Key Features:
                • Cannot be instantiated directly
                • Can have constructors with parameters
                • Can maintain state (variables)
                • Can have method implementations
                • Subclasses enable exhaustive when() expressions
                • Compiler guarantees all possible types
            """.trimIndent()
        )

        // Example 1: Result<T>
        ExampleCard(
            title = "Example 1: Result<T> Pattern",
            examples = listOf(
                handleResult<String>(Result.Success("User data loaded")),
                handleResult<String>(Result.Error(Exception("Network error"), "Failed to fetch")),
                handleResult<String>(Result.Loading())
            )
        )

        // Example 2: UI State
        ExampleCard(
            title = "Example 2: UI State Management",
            examples = listOf(
                "Initial state created",
                "Loading in progress...",
                "Content displayed successfully",
                "Error: Invalid input"
            )
        )

        // Example 3: Navigation Events
        ExampleCard(
            title = "Example 3: Navigation Events",
            examples = listOf(
                "Navigate to: /home",
                "Navigate back to previous screen",
                "Navigate with data: /user/123"
            )
        )

        // Example 4: Payment Methods
        ExampleCard(
            title = "Example 4: Payment Methods",
            examples = listOf(
                processPayment(PaymentMethod.CreditCard("4111111111111111", "123")),
                processPayment(PaymentMethod.PayPal("user@example.com")),
                processPayment(PaymentMethod.ApplePay("token_xyz")),
                processPayment(PaymentMethod.BankTransfer("123456789", "987654321"))
            )
        )

        // Example 5: API Responses
        ExampleCard(
            title = "Example 5: API Response Handling",
            examples = listOf(
                handleApiResponse(ApiResponse.HttpSuccess(200, "{\"status\":\"ok\"}")),
                handleApiResponse(ApiResponse.HttpError(404, "Not found")),
                handleApiResponse(ApiResponse.NetworkError(Exception("Connection lost"))),
                handleApiResponse(ApiResponse.Timeout)
            )
        )
    }
}

@Composable
fun SealedInterfaceExamplesScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Definition Card
        InfoCard(
            title = "What is a Sealed Interface?",
            content = """
                A sealed interface is similar to sealed class but defines a contract/behavior.
                
                Key Features:
                • Cannot be instantiated directly
                • Cannot have state (unless via abstract properties)
                • Cannot have constructors
                • Implementations can be in different files/packages
                • Perfect for defining behavior contracts
                • Great for plugin systems and extensibility
            """.trimIndent()
        )

        // Example 1: Logger
        ExampleCard(
            title = "Example 1: Logger Interface",
            examples = listOf(
                "ConsoleLogger: Logs to standard output",
                "FileLogger: Logs to file system",
                "RemoteLogger: Logs to remote server",
                "Implementations can be in different modules"
            )
        )

        // Example 2: Repository Pattern
        ExampleCard(
            title = "Example 2: Repository Pattern",
            examples = listOf(
                "UserRepository: Manages user data access",
                "ProductRepository: Manages product data access",
                "OrderRepository: Manages order data access",
                "Same interface, different implementations per entity"
            )
        )

        // Example 3: Permissions
        ExampleCard(
            title = "Example 3: Permission Requests",
            examples = listOf(
                handlePermissionRequest(PermissionRequest.CameraPermission(true)),
                handlePermissionRequest(PermissionRequest.LocationPermission(false)),
                handlePermissionRequest(PermissionRequest.StoragePermission(true)),
                handlePermissionRequest(PermissionRequest.NotificationPermission(false))
            )
        )

        // Example 4: Auth Strategies
        ExampleCard(
            title = "Example 4: Authentication Strategies",
            examples = listOf(
                "EmailAuthStrategy: Traditional email/password",
                "GoogleAuthStrategy: OAuth via Google",
                "BiometricAuthStrategy: Fingerprint/Face recognition",
                "Swap implementations at runtime"
            )
        )

        // Example 5: Event Bus
        ExampleCard(
            title = "Example 5: Event Architecture",
            examples = listOf(
                processEvent(Event.UserLoggedIn("user123")),
                processEvent(Event.UserLoggedOut("user123")),
                processEvent(Event.DataUpdated("data_456")),
                processEvent(Event.ErrorOccurred("NullPointerException"))
            )
        )
    }
}

@Composable
fun ComparisonScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Sealed Class vs Sealed Interface",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Comparison Table
        ComparisonTableCard(
            feature = "State/Properties",
            sealedClass = "✓ Can have state",
            sealedInterface = "✗ No state by default"
        )

        ComparisonTableCard(
            feature = "Constructors",
            sealedClass = "✓ Primary constructors",
            sealedInterface = "✗ No constructors"
        )

        ComparisonTableCard(
            feature = "Location Restriction",
            sealedClass = "✓ Same file/package (Kotlin 1.0)",
            sealedInterface = "✗ No restriction (Kotlin 1.1+)"
        )

        ComparisonTableCard(
            feature = "Multiple Inheritance",
            sealedClass = "✗ Single inheritance",
            sealedInterface = "✓ Implement multiple"
        )

        ComparisonTableCard(
            feature = "Method Implementation",
            sealedClass = "✓ Concrete & abstract",
            sealedInterface = "✓ Concrete & abstract"
        )

        Text(
            "When to Use Each",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        UseCaseCard(
            title = "Use SEALED CLASS when:",
            items = listOf(
                "You have a closed hierarchy",
                "You need to store state",
                "Subclasses need constructors",
                "Examples: Result<T>, UI State, Domain Models"
            ),
            backgroundColor = Color(0xFFE3F2FD)
        )

        UseCaseCard(
            title = "Use SEALED INTERFACE when:",
            items = listOf(
                "You define behavior contracts",
                "Implementations in different modules",
                "You want plugin-like architecture",
                "Examples: Logger, Repository, EventHandler"
            ),
            backgroundColor = Color(0xFFF3E5F5)
        )

        Text(
            "Real-World Examples",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        BestPracticeCard(
            title = "❌ Wrong: Using Interface for Result",
            code = """
                sealed interface Result {
                    fun getData(): Any?
                    // Can't store the actual data!
                }
            """.trimIndent(),
            explanation = "Interfaces can't store state, so Result must be a class"
        )

        BestPracticeCard(
            title = "✓ Correct: Class for Result",
            code = """
                sealed class Result<T> {
                    data class Success<T>(val data: T) : Result<T>()
                    data class Error<T>(val exception: Exception) : Result<T>()
                }
            """.trimIndent(),
            explanation = "Sealed class can store data and use generics effectively"
        )

        BestPracticeCard(
            title = "❌ Wrong: Using Class for Logger",
            code = """
                sealed class Logger {
                    // Can only be in same file!
                    // Hard to add implementations
                }
            """.trimIndent(),
            explanation = "Using class limits where implementations can be defined"
        )

        BestPracticeCard(
            title = "✓ Correct: Interface for Logger",
            code = """
                sealed interface Logger {
                    fun log(message: String)
                    // Implementations can be anywhere!
                }
            """.trimIndent(),
            explanation = "Sealed interface allows implementations across the codebase"
        )
    }
}

@Composable
fun InfoCard(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF57F17)
            )
            Text(
                text = content,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp),
                color = Color(0xFF333333)
            )
        }
    }
}

@Composable
fun ExampleCard(title: String, examples: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                examples.forEach { example ->
                    Text(
                        text = "• $example",
                        fontSize = 12.sp,
                        color = Color(0xFF424242),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun ComparisonTableCard(feature: String, sealedClass: String, sealedInterface: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = feature,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(0.35f),
                color = Color(0xFF1565C0)
            )
            Text(
                text = sealedClass,
                fontSize = 12.sp,
                modifier = Modifier.weight(0.325f),
                color = Color(0xFF2E7D32)
            )
            Text(
                text = sealedInterface,
                fontSize = 12.sp,
                modifier = Modifier.weight(0.325f),
                color = Color(0xFFC62828)
            )
        }
    }
}

@Composable
fun UseCaseCard(title: String, items: List<String>, backgroundColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1565C0)
            )
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { item ->
                    Text(
                        text = "→ $item",
                        fontSize = 13.sp,
                        color = Color(0xFF333333)
                    )
                }
            }
        }
    }
}

@Composable
fun BestPracticeCard(title: String, code: String, explanation: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (title.startsWith("✓")) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .background(Color(0xFF263238), RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = code,
                    fontSize = 10.sp,
                    color = Color(0xFF81C784),
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = explanation,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp),
                color = Color(0xFF555555),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    KotlinSealedKeywordTheme {
        MainScreen()
    }
}