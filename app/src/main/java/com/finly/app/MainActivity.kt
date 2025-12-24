package com.finly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.finly.app.presentation.add_transaction.AddTransactionScreen
import com.finly.app.presentation.home.HomeScreen
import com.finly.app.presentation.manage_categories.ManageCategoriesScreen
import com.finly.app.presentation.navigation.Screen
import com.finly.app.ui.theme.FinlyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinlyTheme {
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
                                onNavigateToAddTransaction = {
                                    navController.navigate(Screen.AddTransaction.route)
                                }
                            )
                        }

                        // Route 2: Add Transaction Screen
                        composable(route = Screen.AddTransaction.route) {
                            AddTransactionScreen(
                                onNavigateUp = { navController.navigateUp() },
                                onNavigateToCategoryManagement = {
                                    navController.navigate(Screen.ManageCategories.route)
                                }
                            )
                        }

                        // Route 3: Manage Categories Screen
                        composable(route = Screen.ManageCategories.route) {
                            ManageCategoriesScreen(
                                onNavigateUp = { navController.navigateUp() }
                            )
                        }
                    }
                }
            }
        }
    }
}