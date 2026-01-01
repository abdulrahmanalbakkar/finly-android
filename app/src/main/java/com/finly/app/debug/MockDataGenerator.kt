package com.finly.app.debug

import com.finly.app.data.local.entity.TransactionEntity

/**
 * Generates mock transaction data for Google Play screenshots.
 *
 * HOW TO USE:
 * 1. In HomeViewModel.init{} or a debug entry point, add:
 *    viewModelScope.launch { transactionRepository.insertAll(MockDataGenerator.generateMockTransactions()) }
 * 2. Take your screenshots
 * 3. Remove the code and uninstall/reinstall the app to clear the data
 *
 * IMPORTANT: This is for SCREENSHOT PURPOSES ONLY. Remove before production builds.
 */
object MockDataGenerator {

    /**
     * Generates a variety of realistic transactions over the past 30 days.
     * Returns entities ready to be inserted directly into the database.
     */
    fun generateMockTransactions(): List<TransactionEntity> {
        val currentTime = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        return listOf(
            // === INCOME TRANSACTIONS (with USD) ===
            TransactionEntity(
                id = 0,
                title = "Monthly Salary",
                amount = 4500.00,
                date = currentTime - (1 * oneDay),
                type = "INCOME",
                category = "Salary",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Freelance Project",
                amount = 850.00,
                date = currentTime - (5 * oneDay),
                type = "INCOME",
                category = "Freelance",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Investment Dividend",
                amount = 125.50,
                date = currentTime - (10 * oneDay),
                type = "INCOME",
                category = "Investment",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Birthday Gift",
                amount = 200.00,
                date = currentTime - (15 * oneDay),
                type = "INCOME",
                category = "Gift",
                currencyCode = "USD"
            ),

            // === EXPENSE TRANSACTIONS (with USD) ===
            TransactionEntity(
                id = 0,
                title = "Grocery Shopping",
                amount = 156.42,
                date = currentTime - (0 * oneDay), // Today
                type = "EXPENSE",
                category = "Food",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Coffee & Snacks",
                amount = 18.50,
                date = currentTime - (1 * oneDay),
                type = "EXPENSE",
                category = "Food",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Gas Station",
                amount = 65.00,
                date = currentTime - (2 * oneDay),
                type = "EXPENSE",
                category = "Transport",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Netflix Subscription",
                amount = 15.99,
                date = currentTime - (3 * oneDay),
                type = "EXPENSE",
                category = "Entertainment",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Monthly Rent",
                amount = 1200.00,
                date = currentTime - (4 * oneDay),
                type = "EXPENSE",
                category = "Rent",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Electricity Bill",
                amount = 87.30,
                date = currentTime - (6 * oneDay),
                type = "EXPENSE",
                category = "Bills",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "New Sneakers",
                amount = 129.99,
                date = currentTime - (7 * oneDay),
                type = "EXPENSE",
                category = "Shopping",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Doctor Visit",
                amount = 50.00,
                date = currentTime - (8 * oneDay),
                type = "EXPENSE",
                category = "Health",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Online Course",
                amount = 29.99,
                date = currentTime - (9 * oneDay),
                type = "EXPENSE",
                category = "Education",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Restaurant Dinner",
                amount = 78.50,
                date = currentTime - (11 * oneDay),
                type = "EXPENSE",
                category = "Food",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Phone Bill",
                amount = 45.00,
                date = currentTime - (12 * oneDay),
                type = "EXPENSE",
                category = "Bills",
                currencyCode = "USD"
            ),
            TransactionEntity(
                id = 0,
                title = "Gym Membership",
                amount = 35.00,
                date = currentTime - (14 * oneDay),
                type = "EXPENSE",
                category = "Health",
                currencyCode = "USD"
            ),

            // === INCOME WITH EUR (Multi-currency showcase) ===
            TransactionEntity(
                id = 0,
                title = "Side Project Payment",
                amount = 500.00,
                date = currentTime - (3 * oneDay),
                type = "INCOME",
                category = "Freelance",
                currencyCode = "EUR"
            ),

            // === EXPENSES WITH EUR ===
            TransactionEntity(
                id = 0,
                title = "Amazon Order",
                amount = 89.99,
                date = currentTime - (5 * oneDay),
                type = "EXPENSE",
                category = "Shopping",
                currencyCode = "EUR"
            ),
            TransactionEntity(
                id = 0,
                title = "Spotify Premium",
                amount = 9.99,
                date = currentTime - (7 * oneDay),
                type = "EXPENSE",
                category = "Entertainment",
                currencyCode = "EUR"
            )
        )
    }
}
