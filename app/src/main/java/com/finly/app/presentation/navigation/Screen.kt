package com.finly.app.presentation.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding_screen")
    data object Home : Screen("home_screen")
    data object AddTransaction : Screen("add_transaction_screen?transactionId={transactionId}")
    data object Settings : Screen("settings_screen?scrollToPayPeriod={scrollToPayPeriod}")
    data object DeletedItems : Screen("deleted_items_screen")
    data object TransactionDetails : Screen("transaction_details_screen/{transactionId}")
}