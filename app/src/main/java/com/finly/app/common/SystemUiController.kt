package com.finly.app.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.view.View
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
fun ForceHideSystemBarsInLandscape() {
    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    
    if (isLandscape) {
        // We use SideEffect or regular execution to get the window immediately when composed
        // But DisposableEffect is good for cleanup.
        DisposableEffect(view) {
            // Try to find the DialogWindow first (for BottomSheets/Dialogs)
            val window = findWindow(view) ?: return@DisposableEffect onDispose {}
            
            val insetsController = WindowCompat.getInsetsController(window, view)
            
            // Hide Status Bar
            insetsController.hide(WindowInsetsCompat.Type.statusBars())
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            
            // Handle Cutout
            val originalCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes.layoutInDisplayCutoutMode
            } else {
                0
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val params = window.attributes
                params.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER
                window.attributes = params
            }
            
            onDispose {
                // Restore original cutout mode
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val params = window.attributes
                    params.layoutInDisplayCutoutMode = originalCutoutMode
                    window.attributes = params
                }
                // We typically don't "show" the status bar on dispose here because 
                // returning to the main screen needs to respect the main screen's state.
                // The main screen's LaunchedEffect will re-run if needed, or simply
                // the window focus change handles it.
            }
        }
    }
}

private fun findWindow(view: View): Window? {
    // 1. Try to get the DialogWindow via the View's parent (standard Compose Dialog/Sheet pattern)
    val parent = view.parent
    if (parent is DialogWindowProvider) {
        return parent.window
    }
    
    // 2. Fallback: Traverse context to find Activity window
    // This is useful if called not in a dialog, acting as a safeguard.
    var context = view.context
    while (context is ContextWrapper) {
        if (context is Activity) return context.window
        context = context.baseContext
    }
    return null
}
