package com.finly.app

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier

import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.finly.app.common.AppConfig
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.NotificationHelper
import com.finly.app.data.local.entity.toEntity
import com.finly.app.domain.model.MockData
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.TransactionRepository
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.presentation.add_transaction.AddTransactionScreen
import com.finly.app.presentation.deleted_items.DeletedItemsScreen
import com.finly.app.presentation.home.HomeScreen
import com.finly.app.presentation.navigation.Screen
import com.finly.app.presentation.onboarding.OnboardingScreen
import com.finly.app.presentation.settings.SettingsScreen
import com.finly.app.presentation.transaction_details.TransactionDetailsScreen
import com.finly.app.ui.theme.AppColorScheme
import com.finly.app.ui.theme.FinlyTheme
import com.finly.app.worker.ReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var transactionRepository: TransactionRepository

    @Inject
    lateinit var categoryRepository: CategoryRepository

    private fun configureSystemBars(isLandscape: Boolean, isDark: Boolean) {
        val window = this.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)

        insetsController.isAppearanceLightStatusBars = !isDark

        if (isLandscape) {
            insetsController.hide(WindowInsetsCompat.Type.statusBars())
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            insetsController.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Apply theme and language preference
        runBlocking {
            val prefs = userPreferencesRepository.getUserPreferences().first()
            
            // Theme
            val mode = when (prefs.theme) {
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(mode)
            
            
            // Language - with auto-detection for Arabic regional variants
            val currentAppLocales = AppCompatDelegate.getApplicationLocales()
            val desiredLocales = if (prefs.languageCode == "system") {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                // For Arabic, auto-detect regional variant from system locale
                val localeTag = if (prefs.languageCode == "ar") {
                    val systemLocale = java.util.Locale.getDefault()
                    val systemCountry = systemLocale.country
                    
                    // Map system country to appropriate Arabic regional variant
                    when (systemCountry) {
                        "SY", "LB", "JO", "PS" -> "ar-SY"  // Levant → Syrian Arabic (Levantine calendar)
                        "IQ" -> "ar-IQ"                      // Iraq → Iraqi Arabic (Levantine calendar)
                        "SA", "AE", "KW", "BH", "QA", "OM", "YE" -> "ar-SA"  // Gulf → Saudi Arabic (Gregorian)
                        "EG", "SD", "LY", "TN", "DZ", "MA", "MR" -> "ar-EG"  // North Africa → Egyptian Arabic (Gregorian)
                        else -> "ar-EG"  // Default to Egyptian Arabic (most common)
                    }
                } else {
                    prefs.languageCode
                }
                
                LocaleListCompat.forLanguageTags(localeTag)
            }

            if (currentAppLocales.toLanguageTags() != desiredLocales.toLanguageTags()) {
                AppCompatDelegate.setApplicationLocales(desiredLocales)
            }
            
            NotificationHelper.createNotificationChannel(this@MainActivity)
            
            // Schedule reminder if enabled (with permission check for Android 13+)
            val hasNotificationPermission =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(
                        this@MainActivity, android.Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                } else {
                    true // Pre-Android 13 doesn't require runtime permission
                }

            if (prefs.reminderEnabled && hasNotificationPermission) {
                ReminderScheduler.scheduleReminder(
                    this@MainActivity,
                    prefs.reminderTime,
                    prefs.reminderDays
                )
            } else if (prefs.reminderEnabled && !hasNotificationPermission) {
                // Permission was revoked, disable reminder preference and cancel any scheduled reminders
                MainScope().launch {
                    userPreferencesRepository.setReminderEnabled(false)
                }
                ReminderScheduler.cancelReminder(this@MainActivity)
            }

            // --- INJECT MOCK DATA IF ENABLED ---
            if (AppConfig.enableMockData) {
                // Determine if we need to insert by checking current transaction count
                val currentCount = transactionRepository.getTotalTransactionCount()
                if (currentCount == 0) {
                    // Wipe any existing data just to be safe
                    transactionRepository.deleteAllTransactions()
                    categoryRepository.deleteAllCustomCategories()

                    // Insert custom mock categories
                    val customCategories = MockData.categories.filter { !it.isDefault }
                    categoryRepository.insertAll(customCategories)

                    // Insert mock transactions
                    transactionRepository.insertAll(MockData.transactions)
                }
            }
        }

        // Configure system bars immediately after theme setup
        // We use the configuration from resources which should be updated with the correct night mode context
        // because we called setDefaultNightMode above and super.onCreate.
        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = nightModeFlags == Configuration.UI_MODE_NIGHT_YES
        configureSystemBars(isLandscape, isDark)

        setContent {
            val prefs = runBlocking { userPreferencesRepository.getUserPreferences().first() }
            val colorScheme = AppColorScheme.fromString(prefs.colorScheme)
            
            FinlyTheme(colorScheme = colorScheme) {
                // Set default currency based on locale on first launch
                LaunchedEffect(Unit) {
                    val prefs = userPreferencesRepository.getUserPreferences().first()
                    if (prefs.isFirstLaunch) {
                        val countryCode = Locale.getDefault().country
                        val defaultCurrency = CurrencyConstants.getDefaultCurrencyForCountry(countryCode)
                        userPreferencesRepository.setDefaultCurrency(defaultCurrency)
                        
                        // Add major currencies as favorites by default
                        userPreferencesRepository.addFavoriteCurrency("USD")
                        userPreferencesRepository.addFavoriteCurrency("EUR")
                        
                        userPreferencesRepository.setFirstLaunchComplete()
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    // Determine start destination based on onboarding completion
                    val startDestination = if (prefs.hasCompletedOnboarding) {
                        Screen.Home.route
                    } else {
                        Screen.Onboarding.route
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        // Route 0: Onboarding Screen
                        composable(route = Screen.Onboarding.route) {
                            OnboardingScreen(
                                onFinished = {
                                    MainScope().launch {
                                        userPreferencesRepository.setOnboardingComplete()
                                    }
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        
                        // Route 1: Home Screen
                        composable(route = Screen.Home.route) { backStackEntry ->
                            HomeScreen(
                                onNavigateToAddTransaction = { transactionId ->
                                    navController.navigate(
                                        "add_transaction_screen?transactionId=${transactionId ?: -1}"
                                    )
                                },
                                onNavigateToTransactionDetails = { transactionId, transactionIds ->
                                    // Set IDs on Home's savedStateHandle BEFORE navigating
                                    navController.currentBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("transactionIds", transactionIds.toIntArray())
                                    navController.navigate(
                                        "transaction_details_screen/$transactionId"
                                    )
                                },
                                onNavigateToSettings = { scrollToPayPeriod ->
                                    if (scrollToPayPeriod) {
                                        navController.navigate("settings_screen?scrollToPayPeriod=true")
                                    } else {
                                        navController.navigate("settings_screen?scrollToPayPeriod=false")
                                    }
                                },
                                onNavigateToDeletedItems = {
                                    navController.navigate(Screen.DeletedItems.route)
                                },
                                savedStateHandle = backStackEntry.savedStateHandle
                            )
                        }

                        // Route 2: Add Transaction Screen (Add or Edit)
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
                                onNavigateUp = { navController.navigateUp() },
                                onTransactionDeleted = { transactionId ->
                                    // Pass the deleted transaction ID to the Home screen for undo functionality
                                    navController.getBackStackEntry(Screen.Home.route)
                                        .savedStateHandle
                                        .set("deleted_transaction_id", transactionId)
                                    
                                    // Pop back to Home (dismissing both Add and Details screens if present)
                                    navController.popBackStack(Screen.Home.route, inclusive = false)
                                }
                            )
                        }

                        // Route 3: Settings Screen
                        composable( 
                            route = Screen.Settings.route,
                            arguments = listOf(
                                navArgument("scrollToPayPeriod") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                }
                            )
                        ) { backStackEntry ->
                            val scrollToPayPeriod = backStackEntry.arguments?.getBoolean("scrollToPayPeriod") ?: false
                            SettingsScreen(
                                onNavigateUp = { navController.navigateUp() },
                                onNavigateToDeletedItems = {
                                    navController.navigate(Screen.DeletedItems.route)
                                },
                                scrollToPayPeriod = scrollToPayPeriod
                            )
                        }

                        // Route 4: Deleted Items Screen
                        composable(route = Screen.DeletedItems.route) {
                            DeletedItemsScreen(
                                onNavigateUp = { navController.navigateUp() }
                            )
                        }

                        // Route 5: Transaction Details Screen
                        composable(
                            route = Screen.TransactionDetails.route,
                            arguments = listOf(
                                navArgument("transactionId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->
                            // Read transactionIds from the Home screen's savedStateHandle
                            val transactionIds = navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.get<IntArray>("transactionIds") ?: intArrayOf()
                            TransactionDetailsScreen(
                                onNavigateUp = { navController.navigateUp() },
                                onNavigateToEdit = { transactionId ->
                                    navController.navigate(
                                        "add_transaction_screen?transactionId=$transactionId"
                                    )
                                },
                                transactionIds = transactionIds
                            )
                        }
                    }
                }
            }
        }
    }
}