# Finly - Personal Money Manager

**Package:** `com.finly.app`

**Architecture:** MVVM + Clean Architecture

---

## 🛠️ Tech Stack

| Component             | Technology                        |
|-----------------------|-----------------------------------|
| **Language**          | Kotlin                            |
| **UI**                | Jetpack Compose (Material3)       |
| **Dependency Injection** | Hilt                           |
| **Database**          | Room (SQLite)                     |
| **Async**             | Coroutines & Flow                 |
| **Navigation**        | Jetpack Navigation Compose        |

---

## ✅ What Has Been Built So Far

We have completed **Phase 1 (Foundation)**, **Phase 2 (Core Loop)**, and most of **Phase 3 (Categories)**.

### 1. Data Layer (`data`)

- **Room Database:** `AppDatabase` (Version 2) with auto-migration fallback.
- **Entities:**
  - `TransactionEntity`: Stores ID, title, amount, date, type (Income/Expense), and category name.
  - `CategoryEntity`: Stores ID, name, and type.
- **DAOs:** `TransactionDao` and `CategoryDao` (Reactive queries using Flow).
- **Repositories:** `TransactionRepositoryImpl` and `CategoryRepositoryImpl` handle data operations.
- **Pre-population:** Database automatically inserts default categories (Food, Rent, Salary, etc.) on first install.

### 2. Domain Layer (`domain`)

- **Models:** Pure Kotlin data classes (`Transaction`, `Category`, `TransactionType` Enum).
- **Repository Interfaces:** Defines the contract for data operations.
- **Use Cases (The Logic):**
  - *Transactions:* `GetTransactionsUseCase`, `AddTransactionUseCase` (with validation), `DeleteTransactionUseCase`.
  - *Categories:* `GetCategoriesUseCase`, `AddCategoryUseCase`, `DeleteCategoryUseCase`.

### 3. Presentation Layer (`presentation`)

- **Navigation:** NavHost setup with routes: `Home`, `AddTransaction`, `ManageCategories`.
- **Screens:**
  - **Home (Dashboard):** Displays Total Balance, Income/Expense summary, and a list of recent transactions.
  - **Add Transaction:** Input Title, Amount, Type (Radio), and Dynamic Category Dropdown (fetched from DB).
  - **Manage Categories:** Tabbed UI (Income/Expense) to view, add, and delete custom categories.

---

## 🚀 The Roadmap: What's Next?

If you continue this session or start a new one, here is the prioritized list of tasks to complete the app:

### 1. Implement Search (Phase 3 completion)

**Goal:** Allow users to find specific transactions.

**Tasks:**
- Add `SearchTransactionsUseCase`.
- Add a Search Bar to the `HomeScreen` TopBar.
- Update `HomeViewModel` to filter the list based on the query.

---

### 2. Date & Time Pickers

**Goal:** Currently, transactions save with "Now" (`System.currentTimeMillis()`). Users need to add past transactions.

**Tasks:**
- Add a `DatePicker` dialog to `AddTransactionScreen`.
- Pass the selected timestamp to the ViewModel.

---

### 3. Analytics & Charts (Phase 4)

**Goal:** Visual breakdown of where money is going.

**Tasks:**
- Create a "Statistics" screen.
- Use a library (like **Vico** or **MPAndroidChart**) or draw simple Canvas bars/pies.
- Aggregate data by Category (e.g., "Food: $500", "Rent: $1000").

---

### 4. Edit Transaction

**Goal:** Fix mistakes.

**Tasks:**
- Update `AddTransactionScreen` to accept an optional `transactionId`.
- Load existing data if an ID is passed.
- Update Use Case to handle "Update" (Room `@Update`).

---

### 5. Currency & Settings

**Goal:** Support non-USD currencies.

**Tasks:**
- Create a simple DataStore (Preferences) to save the user's currency symbol (e.g., €, £, ¥).

---

## 📁 Project Structure

```
com.finly.app/
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── dao/
│   │   │   ├── TransactionDao.kt
│   │   │   └── CategoryDao.kt
│   │   └── entity/
│   │       ├── TransactionEntity.kt
│   │       └── CategoryEntity.kt
│   └── repository/
│       ├── TransactionRepositoryImpl.kt
│       └── CategoryRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   ├── Transaction.kt
│   │   ├── Category.kt
│   │   └── TransactionType.kt
│   ├── repository/
│   │   ├── TransactionRepository.kt
│   │   └── CategoryRepository.kt
│   └── usecase/
│       ├── GetTransactionsUseCase.kt
│       ├── AddTransactionUseCase.kt
│       ├── DeleteTransactionUseCase.kt
│       ├── GetCategoriesUseCase.kt
│       ├── AddCategoryUseCase.kt
│       └── DeleteCategoryUseCase.kt
└── presentation/
    ├── navigation/
    │   └── NavGraph.kt
    └── screens/
        ├── home/
        │   ├── HomeScreen.kt
        │   └── HomeViewModel.kt
        ├── addtransaction/
        │   ├── AddTransactionScreen.kt
        │   └── AddTransactionViewModel.kt
        └── categories/
            ├── ManageCategoriesScreen.kt
            └── ManageCategoriesViewModel.kt
```

---

## 🚧 Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Run on an emulator or physical device

---

## 📄 License

*Add your license here*
