# Finly Codebase Tutorial for Developers

Welcome to the Finly Android codebase! This comprehensive tutorial is designed for developers who may not be familiar with modern Android development practices. We'll explain every concept from the ground up.

---

## Table of Contents

1. [Introduction to Modern Android Development](#1-introduction-to-modern-android-development)
2. [Project Structure Overview](#2-project-structure-overview)
3. [Build System & Dependencies](#3-build-system--dependencies)
4. [Clean Architecture Pattern](#4-clean-architecture-pattern)
5. [The Data Layer](#5-the-data-layer)
6. [The Domain Layer](#6-the-domain-layer)
7. [The Presentation Layer](#7-the-presentation-layer)
8. [Dependency Injection with Hilt](#8-dependency-injection-with-hilt)
9. [Jetpack Compose UI](#9-jetpack-compose-ui)
10. [Navigation](#10-navigation)
11. [Theming & Styling](#11-theming--styling)
12. [Background Work](#12-background-work)
13. [Data Flow: A Complete Example](#13-data-flow-a-complete-example)
14. [Common Patterns in This Codebase](#14-common-patterns-in-this-codebase)
15. [Glossary](#15-glossary)

---

## 1. Introduction to Modern Android Development

### What Has Changed?

If you learned Android development years ago, here's what's different now:

| Old Way | Modern Way |
|---------|------------|
| XML layouts | **Jetpack Compose** (Kotlin UI) |
| Activities/Fragments for everything | **Single Activity** with Compose navigation |
| AsyncTask, Loaders | **Kotlin Coroutines** |
| Manual dependency wiring | **Hilt** (Dependency Injection) |
| SQLite with raw queries | **Room** (ORM wrapper for SQLite) |
| SharedPreferences | **DataStore** (type-safe, async) |
| Java | **Kotlin** |

### Key Technologies in Finly

- **Kotlin**: The official language for Android. All code is in Kotlin.
- **Jetpack Compose**: A declarative UI framework where you describe *what* the UI should look like, not *how* to build it.
- **Coroutines**: Kotlin's way of handling asynchronous operations (like database calls).
- **Flow**: A reactive stream that emits values over time (used for observing data changes).
- **Hilt**: A library that automatically provides dependencies where needed.
- **Room**: An abstraction over SQLite that lets you work with Kotlin objects.
- **DataStore**: Replaces SharedPreferences for storing key-value data.

---

## 2. Project Structure Overview

```
app/src/main/java/com/finly/app/
├── FinlyApp.kt              # Application class (Hilt setup)
├── MainActivity.kt          # Single entry point, hosts all screens
├── common/                  # Utilities and constants
├── data/                    # Data layer (database, repositories)
├── di/                      # Dependency injection modules
├── domain/                  # Business logic layer
├── presentation/            # UI layer (screens, ViewModels)
├── ui/                      # Theme and styling
├── widget/                  # Custom UI widgets
└── worker/                  # Background tasks
```

### Why This Structure?

This follows **Clean Architecture**, which separates concerns:

- **data/**: Knows how to get and store data (database, network, files)
- **domain/**: Contains business rules (what the app does)
- **presentation/**: Displays data and handles user input (UI)

Each layer only knows about the layer below it, making the code modular and testable.

---

## 3. Build System & Dependencies

### Understanding `build.gradle.kts`

The build file defines how the app is compiled. Let's break down key parts:

```kotlin
plugins {
    alias(libs.plugins.android.application)  // Basic Android app
    alias(libs.plugins.kotlin.android)       // Kotlin support
    alias(libs.plugins.kotlin.compose)       // Compose compiler
    alias(libs.plugins.ksp)                  // Kotlin Symbol Processing
    alias(libs.plugins.hilt)                 // Dependency injection
    alias(libs.plugins.kotlin.serialization) // JSON serialization
}
```

### What is KSP?

**Kotlin Symbol Processing** reads your code at compile time and generates additional code. Used by:
- **Room**: Generates database query implementations
- **Hilt**: Generates dependency injection code

### Key Dependencies

| Library | Purpose |
|---------|---------|
| `hilt.android` | Dependency injection |
| `androidx.room.runtime` | Database |
| `androidx.datastore.preferences` | Settings storage |
| `androidx.navigation.compose` | Screen navigation |
| `androidx.compose.material3` | UI components |
| `kotlinx.serialization.json` | JSON parsing for backups |
| `androidx.work.runtime.ktx` | Background task scheduling |

---

## 4. Clean Architecture Pattern

Finly uses **Clean Architecture** to separate the app into independent layers:

```mermaid
graph TB
    subgraph Presentation["🖥️ Presentation Layer"]
        UI[Compose Screens]
        VM[ViewModels]
        State[UI State]
    end
    
    subgraph Domain["⚙️ Domain Layer"]
        UC[Use Cases]
        DM[Domain Models]
        RI[Repository Interfaces]
    end
    
    subgraph Data["💾 Data Layer"]
        Repo[Repository Implementations]
        DAO[Room DAOs]
        Entity[Database Entities]
        DS[DataStore]
    end
    
    UI --> VM
    VM --> UC
    UC --> RI
    RI -.-> Repo
    Repo --> DAO
    Repo --> DS
    DAO --> Entity
```

### Why Separate Layers?

1. **Testability**: Each layer can be tested in isolation
2. **Maintainability**: Changes in one layer don't affect others
3. **Flexibility**: Easy to swap implementations (e.g., switch databases)

### The Dependency Rule

- **Presentation** depends on Domain
- **Domain** depends on nothing (pure Kotlin)
- **Data** implements Domain interfaces

---

## 5. The Data Layer

The data layer handles all data operations: database, preferences, files.

### Location
```
data/
├── local/
│   ├── AppDatabase.kt       # Room database definition
│   ├── dao/
│   │   ├── TransactionDao.kt
│   │   └── CategoryDao.kt
│   └── entity/
│       ├── TransactionEntity.kt
│       └── CategoryEntity.kt
├── repository/
│   ├── TransactionRepositoryImpl.kt
│   ├── CategoryRepositoryImpl.kt
│   └── UserPreferencesRepositoryImpl.kt
└── DataStoreExtensions.kt
```

### Room Database

**Room** is an ORM (Object-Relational Mapping) that lets you work with SQLite using Kotlin objects.

#### Entity: The Data Structure

An **Entity** is a Kotlin class that maps to a database table:

```kotlin
// data/local/entity/TransactionEntity.kt

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,              // Auto-increment ID
    val title: String,             // Transaction description
    val amount: Double,            // Money value
    val date: Long,                // Timestamp (milliseconds)
    val type: String,              // "INCOME" or "EXPENSE"
    val category: String,          // Category name
    @ColumnInfo(name = "currency_code", defaultValue = "USD")
    val currencyCode: String = "USD",
    @ColumnInfo(name = "is_deleted", defaultValue = "0")
    val isDeleted: Boolean = false // Soft delete flag
)
```

**Key annotations:**
- `@Entity`: Marks this class as a database table
- `@PrimaryKey(autoGenerate = true)`: Auto-incrementing ID
- `@ColumnInfo`: Customize column name or add defaults

#### DAO: Database Operations

A **DAO** (Data Access Object) defines functions to interact with the database:

```kotlin
// data/local/dao/TransactionDao.kt

@Dao
interface TransactionDao {
    
    // Insert or update a transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
    
    // Delete permanently
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)
    
    // Observe all active transactions (returns Flow)
    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    
    // Get one transaction by ID
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity?
    
    // Soft delete (move to trash)
    @Query("UPDATE transactions SET is_deleted = 1 WHERE id = :id")
    suspend fun softDeleteTransaction(id: Int)
}
```

**Key concepts:**
- `suspend`: This is a coroutine function (runs off the main thread)
- `Flow<List<...>>`: Returns a stream that emits whenever data changes
- `@Query`: Write raw SQL for complex operations

#### Database Definition

```kotlin
// data/local/AppDatabase.kt

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class],
    version = 1,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        const val DATABASE_NAME = "finly_db"
    }
}
```

### Entity ↔ Domain Model Conversion

Entities are database-specific. Domain models are business logic objects. We convert between them:

```kotlin
// In TransactionEntity.kt

// Convert Entity → Domain Model
fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = TransactionType.valueOf(type), // String → Enum
        category = category,
        currencyCode = currencyCode,
        isDeleted = isDeleted
    )
}

// Convert Domain Model → Entity
fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = type.name, // Enum → String
        category = category,
        currencyCode = currencyCode,
        isDeleted = isDeleted
    )
}
```

### Repository Implementation

The repository sits between the DAO and Use Cases. It converts entities to domain models:

```kotlin
// data/repository/TransactionRepositoryImpl.kt

class TransactionRepositoryImpl(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getTransactions(): Flow<List<Transaction>> {
        return dao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }  // Convert each entity
        }
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        dao.insertTransaction(transaction.toEntity())
    }
    
    // ... more methods
}
```

### DataStore for Preferences

DataStore replaces SharedPreferences. It's type-safe and async:

```kotlin
// Defined in DataStoreExtensions.kt
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

// Used in UserPreferencesRepositoryImpl.kt
class UserPreferencesRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {
    
    override fun getUserPreferences(): Flow<UserPreferences> {
        return dataStore.data.map { preferences ->
            UserPreferences(
                defaultCurrency = preferences[DEFAULT_CURRENCY_KEY] ?: "USD",
                theme = preferences[THEME_KEY] ?: "system",
                // ... more preferences
            )
        }
    }
    
    override suspend fun setDefaultCurrency(code: String) {
        dataStore.edit { preferences ->
            preferences[DEFAULT_CURRENCY_KEY] = code
        }
    }
}
```

---

## 6. The Domain Layer

The domain layer contains pure business logic. No Android-specific code!

### Location
```
domain/
├── model/
│   ├── Transaction.kt
│   ├── Category.kt
│   ├── Currency.kt
│   ├── UserPreferences.kt
│   └── SortOption.kt
├── repository/
│   ├── TransactionRepository.kt      # Interface
│   ├── CategoryRepository.kt         # Interface
│   └── UserPreferencesRepository.kt  # Interface
└── usecase/
    ├── AddTransactionUseCase.kt
    ├── GetTransactionsUseCase.kt
    ├── DeleteTransactionUseCase.kt
    └── ... more use cases
```

### Domain Models

Domain models are simple data classes representing business concepts:

```kotlin
// domain/model/Transaction.kt

@Serializable  // For JSON backup/restore
data class Transaction(
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val date: Long,
    val type: TransactionType,
    val category: String,
    val currencyCode: String = "USD",
    val isDeleted: Boolean = false
)

@Serializable
enum class TransactionType {
    INCOME,
    EXPENSE
}
```

**Key points:**
- No Room annotations (database-agnostic)
- Uses `@Serializable` for JSON (backup feature)
- Uses Kotlin enum for type-safety

### Repository Interfaces

Interfaces define *what* operations are available, not *how* they work:

```kotlin
// domain/repository/TransactionRepository.kt

interface TransactionRepository {
    
    // Observe all active transactions
    fun getTransactions(): Flow<List<Transaction>>
    
    // Save a transaction
    suspend fun insertTransaction(transaction: Transaction)
    
    // Get by ID
    suspend fun getTransactionById(id: Int): Transaction?
    
    // Soft delete (move to trash)
    suspend fun softDeleteTransaction(transaction: Transaction)
    
    // Restore from trash
    suspend fun restoreTransaction(transaction: Transaction)
    
    // ... more operations
}
```

**Why interfaces?**
- The domain layer doesn't know about Room
- Easy to swap implementations (e.g., mock for testing)
- Data layer provides the concrete implementation

### Use Cases

Use cases encapsulate one specific business operation. They contain validation and business rules:

```kotlin
// domain/usecase/AddTransactionUseCase.kt

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    @Throws(InvalidTransactionException::class)
    suspend operator fun invoke(transaction: Transaction) {
        // Business rule: title cannot be empty
        if (transaction.title.isBlank()) {
            throw InvalidTransactionException.EmptyDescriptionException()
        }
        // Business rule: amount must be positive
        if (transaction.amount <= 0) {
            throw InvalidTransactionException.InvalidAmountException()
        }
        // All validations passed, save
        repository.insertTransaction(transaction)
    }
}

// Custom exceptions for validation errors
sealed class InvalidTransactionException : Exception() {
    class EmptyDescriptionException : InvalidTransactionException()
    class InvalidAmountException : InvalidTransactionException()
}
```

**Key concepts:**
- `operator fun invoke`: Lets you call the use case like a function: `addTransactionUseCase(transaction)`
- `@Inject`: Hilt provides the repository automatically
- Throws typed exceptions for specific errors
- Single responsibility: one use case = one action

---

## 7. The Presentation Layer

The presentation layer handles UI and user interaction.

### Location
```
presentation/
├── home/
│   ├── HomeScreen.kt         # Composable UI
│   ├── HomeViewModel.kt      # Business logic + state
│   ├── HomeState.kt          # UI state data class
│   └── components/           # Reusable UI pieces
├── add_transaction/
│   ├── AddTransactionScreen.kt
│   ├── AddTransactionViewModel.kt
│   └── AddTransactionState.kt
├── settings/
├── onboarding/
├── deleted_items/
└── navigation/
    └── Screen.kt             # Route definitions
```

### The ViewModel

ViewModels survive configuration changes (like rotation) and hold UI state:

```kotlin
// presentation/home/HomeViewModel.kt

@HiltViewModel
class HomeViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    userPreferencesRepository: UserPreferencesRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val restoreTransactionUseCase: RestoreTransactionUseCase
) : ViewModel() {

    // Internal mutable state
    private val _filterState = MutableStateFlow(TransactionFilterState())
    
    // Combine multiple data sources into one UI state
    val homeState: StateFlow<HomeState> = combine(
        getTransactionsUseCase(),              // All transactions
        userPreferencesRepository.getUserPreferences(), // User settings
        _filterState                           // Current filters
    ) { transactions, preferences, filters ->
        // Transform data into UI state
        HomeState(
            transactions = applyFilters(transactions, filters),
            currencyBalances = calculateBalances(transactions),
            defaultCurrency = preferences.defaultCurrency,
            // ...
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState()
    )
    
    // Handle user actions
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}
```

**Key concepts:**
- `@HiltViewModel`: Hilt creates and injects this ViewModel
- `StateFlow`: A stream that always has a current value
- `combine`: Merges multiple flows into one
- `viewModelScope`: Coroutine scope tied to ViewModel lifecycle

### UI State

State is a data class holding everything the UI needs to render:

```kotlin
// presentation/home/HomeState.kt

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val currencyBalances: List<CurrencyBalance> = emptyList(),
    val defaultCurrency: Currency? = null,
    val filterState: TransactionFilterState = TransactionFilterState(),
    val isLoading: Boolean = true,
    val hasActiveFilters: Boolean = false
)

data class TransactionFilterState(
    val query: String = "",
    val types: Set<TransactionType> = emptySet(),
    val categories: Set<String> = emptySet(),
    val dateRange: Pair<Long?, Long?> = null to null
)
```

**Why a state class?**
- Single source of truth for the UI
- Easy to debug and test
- Composables just read and display this data

---

## 8. Dependency Injection with Hilt

### What is Dependency Injection?

Instead of creating objects manually, Hilt creates them and provides them where needed.

**Without DI:**
```kotlin
class HomeViewModel {
    // Manual creation - hard to test, tightly coupled
    private val repository = TransactionRepositoryImpl(
        AppDatabase.getInstance(context).transactionDao()
    )
}
```

**With DI:**
```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TransactionRepository  // Hilt provides this
) : ViewModel()
```

### Setting Up Hilt

#### 1. Application Class

```kotlin
// FinlyApp.kt

@HiltAndroidApp
class FinlyApp : Application()
```

This annotation triggers Hilt's code generation.

#### 2. The Module

Modules tell Hilt how to create objects:

```kotlin
// di/AppModule.kt

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Provide the DataStore
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    // Provide the database
    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
        .fallbackToDestructiveMigration()
        .addCallback(/*...*/)  // Pre-populate categories
        .build()
    }

    // Provide the DAO
    @Provides
    @Singleton
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    // Provide the repository implementation
    @Provides
    @Singleton
    fun provideTransactionRepository(dao: TransactionDao): TransactionRepository {
        return TransactionRepositoryImpl(dao)
    }
}
```

**Key annotations:**
- `@Module`: Contains provider methods
- `@InstallIn(SingletonComponent::class)`: Available app-wide
- `@Provides`: Tells Hilt how to create this type
- `@Singleton`: Only one instance exists

#### 3. Using Injected Dependencies

**In ViewModel:**
```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase
) : ViewModel()
```

**In Activity:**
```kotlin
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository
}
```

---

## 9. Jetpack Compose UI

### What is Compose?

Compose is a **declarative** UI framework. You describe what the UI should look like given the current state, and Compose handles creating and updating views.

### Core Concepts

#### Composable Functions

Functions that describe UI:

```kotlin
@Composable
fun TransactionItem(
    transaction: Transaction,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = transaction.title)
            Text(
                text = "${transaction.amount}",
                color = if (transaction.type == TransactionType.INCOME) 
                    Color.Green else Color.Red
            )
        }
    }
}
```

**Key points:**
- `@Composable` annotation marks UI functions
- Functions receive data as parameters
- Use `Modifier` for styling and layout
- No return value - just call other composables

#### State in Compose

Compose re-runs composables when state changes:

```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    // Collect state from ViewModel
    val state by viewModel.homeState.collectAsState()
    
    // UI updates automatically when state changes
    if (state.isLoading) {
        CircularProgressIndicator()
    } else {
        LazyColumn {
            items(state.transactions) { transaction ->
                TransactionItem(transaction)
            }
        }
    }
}
```

**Key functions:**
- `collectAsState()`: Converts Flow to Compose State
- `remember`: Survives recomposition
- `rememberSaveable`: Survives configuration changes

#### Modifiers

Modifiers customize composables:

```kotlin
Text(
    text = "Hello",
    modifier = Modifier
        .fillMaxWidth()           // Fill parent width
        .padding(16.dp)           // Add padding
        .background(Color.Blue)   // Background color
        .clickable { /* action */ } // Make clickable
)
```

**Order matters!** `padding` then `background` ≠ `background` then `padding`.

---

## 10. Navigation

Finly uses **Navigation Compose** with a single Activity.

### Defining Routes

```kotlin
// presentation/navigation/Screen.kt

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding_screen")
    data object Home : Screen("home_screen")
    data object AddTransaction : Screen("add_transaction_screen?transactionId={transactionId}")
    data object Settings : Screen("settings_screen")
    data object DeletedItems : Screen("deleted_items_screen")
}
```

### Setting Up Navigation

```kotlin
// In MainActivity.kt

@Composable
fun MainContent() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // Route definitions
        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToAddTransaction = { transactionId ->
                    navController.navigate(
                        "add_transaction_screen?transactionId=${transactionId ?: -1}"
                    )
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(
            route = Screen.AddTransaction.route,
            arguments = listOf(
                navArgument("transactionId") { 
                    defaultValue = -1 
                    type = NavType.IntType
                }
            )
        ) {
            AddTransactionScreen(
                onNavigateUp = { navController.navigateUp() }
            )
        }
        
        // ... more routes
    }
}
```

### Passing Arguments

For editing a transaction, pass the ID:

```kotlin
// Navigate with argument
navController.navigate("add_transaction_screen?transactionId=5")

// Access in ViewModel
@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,  // Hilt provides this
    // ...
) : ViewModel() {
    
    private val transactionId: Int = savedStateHandle.get<Int>("transactionId") ?: -1
    
    init {
        if (transactionId != -1) {
            loadTransaction(transactionId)  // Edit mode
        }
    }
}
```

---

## 11. Theming & Styling

### Material 3 Theming

Finly uses Material 3 with multiple color schemes:

```kotlin
// ui/theme/Theme.kt

@Composable
fun FinlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorScheme: AppColorScheme = AppColorScheme.GREEN,
    content: @Composable () -> Unit
) {
    val selectedColorScheme = when (colorScheme) {
        AppColorScheme.GREEN -> if (darkTheme) GreenDarkColorScheme else GreenLightColorScheme
        AppColorScheme.BLUE -> if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
        AppColorScheme.PURPLE -> if (darkTheme) PurpleDarkColorScheme else PurpleLightColorScheme
        // ... more schemes
    }

    MaterialTheme(
        colorScheme = selectedColorScheme,
        typography = Typography,
        content = content
    )
}
```

### Using Theme Colors

```kotlin
@Composable
fun MyComponent() {
    // Access current theme colors
    Text(
        text = "Primary colored text",
        color = MaterialTheme.colorScheme.primary
    )
    
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        // Content
    }
}
```

### Color Schemes

Each scheme has light and dark variants with these colors:
- `primary`, `onPrimary`, `primaryContainer`
- `secondary`, `onSecondary`, `secondaryContainer`
- `tertiary`, `onTertiary`, `tertiaryContainer`
- `error`, `onError`, `errorContainer`
- `background`, `onBackground`
- `surface`, `onSurface`, `surfaceVariant`
- `outline`

---

## 12. Background Work

### Reminder Notifications

Finly schedules daily reminders using AlarmManager:

```kotlin
// worker/ReminderScheduler.kt

object ReminderScheduler {
    
    fun scheduleReminder(
        context: Context,
        time: String,      // "20:00"
        days: Set<Int>     // 1=Monday, 7=Sunday
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        
        // Parse time
        val (hour, minute) = time.split(":").map { it.toInt() }
        
        // Schedule for each selected day
        days.forEach { dayOfWeek ->
            val calendar = calculateNextAlarmTime(dayOfWeek, hour, minute)
            
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(/*...*/)
            
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
}
```

### BroadcastReceivers

```kotlin
// worker/AlarmReceiver.kt

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Show notification
        NotificationHelper.showReminderNotification(context)
        
        // Reschedule for next week
        rescheduleReminder(context)
    }
}

// worker/BootReceiver.kt
// Re-schedules alarms after device reboot
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reload preferences and reschedule reminders
        }
    }
}
```

---

## 13. Data Flow: A Complete Example

Let's trace what happens when a user adds a new transaction:

```mermaid
sequenceDiagram
    participant User
    participant AddTransactionScreen
    participant AddTransactionViewModel
    participant AddTransactionUseCase
    participant TransactionRepository
    participant TransactionRepositoryImpl
    participant TransactionDao
    participant RoomDatabase
    
    User->>AddTransactionScreen: Fills form, clicks Save
    AddTransactionScreen->>AddTransactionViewModel: saveTransaction()
    AddTransactionViewModel->>AddTransactionUseCase: invoke(transaction)
    
    Note over AddTransactionUseCase: Validates title & amount
    
    alt Validation fails
        AddTransactionUseCase-->>AddTransactionViewModel: throws Exception
        AddTransactionViewModel-->>AddTransactionScreen: Shows error message
    else Validation passes
        AddTransactionUseCase->>TransactionRepository: insertTransaction()
        TransactionRepository->>TransactionRepositoryImpl: insertTransaction()
        TransactionRepositoryImpl->>TransactionDao: insertTransaction(entity)
        TransactionDao->>RoomDatabase: SQL INSERT
        RoomDatabase-->>TransactionDao: Success
        TransactionDao-->>AddTransactionViewModel: Complete
        AddTransactionViewModel-->>AddTransactionScreen: Navigate back
    end
```

### Code Walkthrough

**1. User clicks Save in UI:**
```kotlin
// AddTransactionScreen.kt
Button(
    onClick = { viewModel.saveTransaction() },
    enabled = !state.isSaving
) {
    Text("Save Transaction")
}
```

**2. ViewModel calls Use Case:**
```kotlin
// AddTransactionViewModel.kt
fun saveTransaction() {
    viewModelScope.launch {
        _uiState.update { it.copy(isSaving = true) }
        try {
            val transaction = Transaction(
                title = _uiState.value.title,
                amount = _uiState.value.amount,
                type = _uiState.value.type,
                category = _uiState.value.category,
                date = _uiState.value.date,
                currencyCode = _uiState.value.currency.code
            )
            addTransactionUseCase(transaction)  // Calls invoke()
            // Success - trigger navigation
            _events.emit(UiEvent.NavigateBack)
        } catch (e: InvalidTransactionException) {
            // Show error
            val message = when (e) {
                is InvalidTransactionException.EmptyDescriptionException -> "Enter a description"
                is InvalidTransactionException.InvalidAmountException -> "Enter a valid amount"
            }
            _uiState.update { it.copy(error = message) }
        } finally {
            _uiState.update { it.copy(isSaving = false) }
        }
    }
}
```

**3. Use Case validates and saves:**
```kotlin
// AddTransactionUseCase.kt
suspend operator fun invoke(transaction: Transaction) {
    if (transaction.title.isBlank()) {
        throw InvalidTransactionException.EmptyDescriptionException()
    }
    if (transaction.amount <= 0) {
        throw InvalidTransactionException.InvalidAmountException()
    }
    repository.insertTransaction(transaction)
}
```

**4. Repository converts and persists:**
```kotlin
// TransactionRepositoryImpl.kt
override suspend fun insertTransaction(transaction: Transaction) {
    dao.insertTransaction(transaction.toEntity())
}
```

**5. Room observes the change:**
```kotlin
// HomeScreen automatically updates because it collects:
val state by viewModel.homeState.collectAsState()

// Which comes from:
getTransactionsUseCase()  // Returns Flow<List<Transaction>>
```

---

## 14. Common Patterns in This Codebase

### 1. Extension Functions for Conversion

```kotlin
// Entity → Domain
fun TransactionEntity.toDomain(): Transaction { ... }

// Domain → Entity  
fun Transaction.toEntity(): TransactionEntity { ... }
```

### 2. Sealed Classes for Type-Safe States

```kotlin
sealed class InvalidTransactionException : Exception() {
    class EmptyDescriptionException : InvalidTransactionException()
    class InvalidAmountException : InvalidTransactionException()
}
```

### 3. State Holder Pattern

```kotlin
data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    // ... all UI data in one place
)
```

### 4. Use Case Pattern

One use case = one action. Keeps ViewModels thin:
- `AddTransactionUseCase`
- `GetTransactionsUseCase`
- `DeleteTransactionUseCase`
- `RestoreTransactionUseCase`

### 5. Flow with StateFlow

```kotlin
// Private mutable
private val _state = MutableStateFlow(InitialState())

// Public immutable
val state: StateFlow<State> = _state.asStateFlow()
```

---

## 15. Glossary

| Term | Definition |
|------|------------|
| **Composable** | A Kotlin function annotated with `@Composable` that describes UI |
| **Coroutine** | A lightweight thread for async operations |
| **DAO** | Data Access Object - interface for database operations |
| **DataStore** | Modern replacement for SharedPreferences |
| **Entity** | A Room database table represented as a Kotlin class |
| **Flow** | A Kotlin type that emits values over time (like a stream) |
| **Hilt** | Google's dependency injection library for Android |
| **KSP** | Kotlin Symbol Processing - code generation at compile time |
| **Modifier** | Compose object for styling and layout |
| **NavHost** | Container for navigation in Compose |
| **Repository** | Abstraction over data sources |
| **Room** | Google's ORM for SQLite databases |
| **StateFlow** | A Flow that always has a current value |
| **Use Case** | A class encapsulating one business action |
| **ViewModel** | Holds UI state, survives configuration changes |

---

## Next Steps

1. **Run the app** and explore the UI
2. **Set breakpoints** in `HomeViewModel` to see data flow
3. **Add a new feature** by following the patterns:
   - Create domain model if needed
   - Add DAO methods if database changes needed
   - Create use case for business logic
   - Create/update ViewModel
   - Build Compose UI

For any questions, refer to official documentation:
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Room](https://developer.android.com/training/data-storage/room)
- [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html)

Happy coding! 🚀
