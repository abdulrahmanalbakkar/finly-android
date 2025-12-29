package com.finly.app

import android.os.Bundle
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
import androidx.core.os.LocaleListCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.presentation.add_transaction.AddTransactionScreen
import com.finly.app.presentation.home.HomeScreen
import com.finly.app.presentation.navigation.Screen
import com.finly.app.presentation.onboarding.OnboardingScreen
import com.finly.app.presentation.settings.SettingsScreen
import com.finly.app.ui.theme.FinlyTheme
import dagger.hilt.android.AndroidEntryPoint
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
        }

        setContent {
            val prefs = runBlocking { userPreferencesRepository.getUserPreferences().first() }
            val colorScheme = com.finly.app.ui.theme.AppColorScheme.fromString(prefs.colorScheme)
            
            FinlyTheme(colorScheme = colorScheme) {
                val configuration = androidx.compose.ui.platform.LocalConfiguration.current
                val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                
                val isDark = isSystemInDarkTheme()
                
                // Handle System UI (Status Bar & Cutout)
                LaunchedEffect(isLandscape, isDark) {
                    val window = this@MainActivity.window
                    val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)

                    // Control status bar icons color:
                    // If in Dark Mode -> Light Icons (isAppearanceLightStatusBars = false)
                    // If in Light Mode -> Dark Icons (isAppearanceLightStatusBars = true)
                    insetsController.isAppearanceLightStatusBars = !isDark

                    if (isLandscape) {
                        // Hide Status Bar
                        insetsController.hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
                        insetsController.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        
                        // Avoid Cutout (Don't let content flow into camera area in landscape)
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                            val params = window.attributes
                            params.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER
                            window.attributes = params
                        }
                    } else {
                        // Show Status Bar
                        insetsController.show(androidx.core.view.WindowInsetsCompat.Type.statusBars())
                        
                        // Allow Edge-to-Edge (Default)
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                            val params = window.attributes
                            params.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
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
                                    kotlinx.coroutines.MainScope().launch {
                                        userPreferencesRepository.setOnboardingComplete()
                                    }
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        
                        // Route 1: Home Screen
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
                                onNavigateUp = { navController.navigateUp() }
                            )
                        }

                        // Route 3: Settings Screen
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