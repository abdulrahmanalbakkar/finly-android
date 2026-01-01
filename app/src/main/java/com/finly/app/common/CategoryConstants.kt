package com.finly.app.common

/**
 * Default category names for new app installations.
 *
 * These categories are seeded into the database on first launch
 * and marked as system defaults (cannot be deleted). The names
 * are stored in English and localized at display time using
 * [getLocalizedCategoryName].
 *
 * @see com.finly.app.data.local.AppDatabase For category seeding logic.
 */
object CategoryConstants {
    
    /**
     * Default expense categories covering common spending types.
     */
    val expenseCategories = listOf(
        "General",
        "Education",
        "Health",
        "Shopping",
        "Entertainment",
        "Bills",
        "Rent",
        "Transport",
        "Food"
    )

    /**
     * Default income categories covering common income sources.
     */
    val incomeCategories = listOf(
        "Other",
        "Gift",
        "Investment",
        "Business",
        "Freelance",
        "Salary"
    )
}