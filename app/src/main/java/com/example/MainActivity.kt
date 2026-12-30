package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MiranolApp
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.MiranolTheme
import com.example.ui.viewmodel.MiranolViewModel
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge and render Miranol with live Light/Dark/System theme
        enableEdgeToEdge()
        setContent {
            val vm: MiranolViewModel = viewModel()
            val appState by vm.appState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDark = when (appState.settings.themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            MiranolTheme(darkTheme = useDark) {
                MiranolApp(viewModel = vm)
            }
        }
    }
}
