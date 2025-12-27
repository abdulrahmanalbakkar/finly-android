package com.finly.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.presentation.add_transaction.AddTransactionScreen
import com.finly.app.presentation.home.HomeScreen
import com.finly.app.presentation.manage_categories.ManageCategoriesScreen
import com.finly.app.presentation.navigation.Screen
import com.finly.app.presentation.settings.SettingsScreen
import com.finly.app.ui.theme.FinlyTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import java.util.Locale
import javax.inject.Inject
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Apply theme preference
        runBlocking {
            val prefs = userPreferencesRepository.getUserPreferences().first()
            val mode = when (prefs.theme) {
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        setContent {
            FinlyTheme {
                // Set default currency based on locale on first launch
                LaunchedEffect(Unit) {
                    val prefs = userPreferencesRepository.getUserPreferences().first()
                    if (prefs.isFirstLaunch) {
                        val countryCode = Locale.getDefault().country
                        val defaultCurrency = CurrencyConstants.getDefaultCurrencyForCountry(countryCode)
                        userPreferencesRepository.setDefaultCurrency(defaultCurrency)
                        userPreferencesRepository.setFirstLaunchComplete()
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route
                    ) {
                        // Route 1: Home Screen
                        composable(route = Screen.Home.route) {
                            HomeScreen(
                                onNavigateToAddTransaction = { transactionId ->
                                    val route = if (transactionId != null) {
                                        "add_transaction_screen?transactionId=$transactionId"
                                    } else {
                                        "add_transaction_screen?transactionId=-1" // Explicitly pass default or leave empty if handled
                                    }
                                    // Cleaner: construct route using Screen object if possible, but manual string is easy here.
                                    // Actually, let's just append param.
                                    navController.navigate(
                                        "add_transaction_screen?transactionId=${transactionId ?: -1}"
                                    )
                                },
                                onNavigateToSettings = {
                                    navController.navigate(Screen.Settings.route)
                                }
                            )
                        }

                        // Route 2: Add Transaction Screen (Add or Edit)
                        composable(
                            route = Screen.AddTransaction.route,
                            arguments = listOf(
                                navArgument("transactionId") { 
                                    defaultValue = -1 
                                    type = androidx.navigation.NavType.IntType
                                }
                            )
                        ) {
                            AddTransactionScreen(
                                onNavigateUp = { navController.navigateUp() },
                                onNavigateToCategoryManagement = { type ->
                                    navController.navigate(Screen.ManageCategories.route + "?tab=${type.name}")
                                }
                            )
                        }

                        // Route 3: Manage Categories Screen
                        composable(
                            route = Screen.ManageCategories.route + "?tab={tab}",
                            arguments = listOf(navArgument("tab") { defaultValue = "EXPENSE" })
                        ) {
                            ManageCategoriesScreen(
                                onNavigateUp = { navController.navigateUp() }
                            )
                        }

                        // Route 4: Settings Screen
                        composable(route = Screen.Settings.route) {
                            SettingsScreen(
                                onNavigateUp = { navController.navigateUp() }
                            )
                        }
                    }
                }
            }
        }
    }
}