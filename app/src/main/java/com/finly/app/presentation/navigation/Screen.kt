package com.finly.app.presentation.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home_screen")
    data object AddTransaction : Screen("add_transaction_screen?transactionId={transactionId}")
    data object ManageCategories : Screen("manage_categories_screen")
    data object Settings : Screen("settings_screen")
}