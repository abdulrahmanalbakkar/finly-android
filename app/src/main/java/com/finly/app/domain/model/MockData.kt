package com.finly.app.domain.model

import com.finly.app.domain.model.TransactionType.*

object MockData {
    val categories = listOf(
        Category(1, "Food", EXPENSE, true, 1),
        Category(2, "Shopping", EXPENSE, true, 2),
        Category(3, "Transport", EXPENSE, true, 3),
        Category(4, "Rent", EXPENSE, true, 4),
        Category(5, "Entertainment", EXPENSE, true, 5),
        Category(6, "Health", EXPENSE, true, 6),
        Category(7, "Education", EXPENSE, true, 7),
        Category(8, "Bills", EXPENSE, true, 8),
        Category(9, "Salary", INCOME, true, 1),
        Category(10, "Freelance", INCOME, true, 2),
        Category(11, "Investment", INCOME, true, 3),
        Category(12, "Gift", INCOME, true, 4)
    )

    val transactions by lazy {
        val list = mutableListOf<Transaction>()
        val currentTime = System.currentTimeMillis()
        val twoYearsInMillis = 730L * 24 * 60 * 60 * 1000
        val startTime = currentTime - twoYearsInMillis

        var idCounter = 1

        for (i in 0..1500) {
            val randomTime = startTime + (Math.random() * twoYearsInMillis).toLong()
            val isExpense = Math.random() > 0.2
            val type = if (isExpense) EXPENSE else INCOME

            val validCategories = categories.filter { it.type == type }
            val category = validCategories[(Math.random() * validCategories.size).toInt()]

            val amount = if (isExpense) {
                5.0 + (Math.random() * 195.0)
            } else {
                500.0 + (Math.random() * 4500.0)
            }

            val roundedAmount = Math.round(amount * 100) / 100.0

            val titles = if (isExpense) {
                when (category.name) {
                    "Food" -> listOf("Groceries", "Coffee Shop", "Dinner at Restaurant", "Fast Food", "Snacks")
                    "Shopping" -> listOf("Amazon Order", "Clothing Store", "Electronics", "Home Goods", "New Shoes")
                    "Transport" -> listOf("Gas Station", "Uber/Lyft", "Public Transit", "Parking", "Car Repair")
                    "Rent" -> listOf("Monthly Rent", "Apartment Fee", "Maintenance", "Storage Unit")
                    "Entertainment" -> listOf("Movie Tickets", "Netflix Subscription", "Concert", "Game Purchase", "Spotify")
                    "Health" -> listOf("Pharmacy", "Doctor Visit", "Gym Membership", "Vitamins", "Dental")
                    "Education" -> listOf("Bookstore", "Online Course", "Tuition", "Supplies", "Workshop")
                    "Bills" -> listOf("Electricity", "Water Bill", "Internet Provider", "Phone Bill", "Insurance")
                    else -> listOf("Store Purchase", "Online Order", "Miscellaneous")
                }
            } else {
                when (category.name) {
                    "Salary" -> listOf("Monthly Salary", "Bonus", "Part-time Job")
                    "Freelance" -> listOf("Side Project", "Client Work", "Consulting", "Design Gig")
                    "Investment" -> listOf("Stock Dividend", "Crypto Sale", "Interest", "Bond Yield")
                    "Gift" -> listOf("Birthday Gift", "Holiday Money", "Returned Cash", "Friend Transfer")
                    else -> listOf("Income", "Deposit", "Refund")
                }
            }
            val title = titles[(Math.random() * titles.size).toInt()]

            list.add(
                Transaction(
                    id = idCounter++,
                    title = title,
                    amount = roundedAmount,
                    date = randomTime,
                    type = type,
                    category = category.name,
                    currencyCode = if (Math.random() > 0.9) "EUR" else "USD"
                )
            )
        }

        list.sortedByDescending { it.date }
    }
}
