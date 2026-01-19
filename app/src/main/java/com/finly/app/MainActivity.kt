package com.finly.app

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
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
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.NotificationHelper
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
            
            // Language
            val currentAppLocales = AppCompatDelegate.getApplicationLocales()
            val desiredLocales = if (prefs.languageCode == "system") {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(prefs.languageCode)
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
        }

        setContent {
            val prefs = runBlocking { userPreferencesRepository.getUserPreferences().first() }
            val colorScheme = AppColorScheme.fromString(prefs.colorScheme)
            
            FinlyTheme(colorScheme = colorScheme) {
                val configuration = LocalConfiguration.current
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                val isDark = isSystemInDarkTheme()
                
                // Handle System UI (Status Bar & Cutout)
                LaunchedEffect(isLandscape, isDark) {
                    val window = this@MainActivity.window
                    val insetsController = WindowCompat.getInsetsController(window, window.decorView)

                    // Control status bar icons color:
                    // If in Dark Mode -> Light Icons (isAppearanceLightStatusBars = false)
                    // If in Light Mode -> Dark Icons (isAppearanceLightStatusBars = true)
                    insetsController.isAppearanceLightStatusBars = !isDark

                    if (isLandscape) {
                        // Hide Status Bar
                        insetsController.hide(WindowInsetsCompat.Type.statusBars())
                        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        
                        // Avoid Cutout (Don't let content flow into camera area in landscape)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            val params = window.attributes
                            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER
                            window.attributes = params
                        }
                    } else {
                        // Show Status Bar
                        insetsController.show(WindowInsetsCompat.Type.statusBars())
                        
                        // Allow Edge-to-Edge (Default)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            val params = window.attributes
                            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                            window.attributes = params
                        }
                    }
                }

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
                                onNavigateToTransactionDetails = { transactionId ->
                                    navController.navigate(
                                        "transaction_details_screen/$transactionId"
                                    )
                                },
                                onNavigateToSettings = { scrollToPayPeriod ->
                                    if (scrollToPayPeriod == true) {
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
                        ) {
                            TransactionDetailsScreen(
                                onNavigateUp = { navController.navigateUp() },
                                onNavigateToEdit = { transactionId ->
                                    navController.navigate(
                                        "add_transaction_screen?transactionId=$transactionId"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}