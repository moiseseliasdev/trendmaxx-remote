package com.trendmaxx.remote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trendmaxx.remote.ui.AppViewModelFactory
import com.trendmaxx.remote.ui.navigation.AppNav
import com.trendmaxx.remote.ui.screens.settings.SettingsViewModel
import com.trendmaxx.remote.ui.theme.TrendMaxxRemoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer(applicationContext)
        val viewModelFactory = AppViewModelFactory(container)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = viewModelFactory)
            val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
            TrendMaxxRemoteTheme(themeMode = themeMode) {
                AppNav(viewModelFactory = viewModelFactory, settingsViewModel = settingsViewModel)
            }
        }
    }
}
