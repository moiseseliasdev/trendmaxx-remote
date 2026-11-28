package com.trendmaxx.remote.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.trendmaxx.remote.ui.AppViewModelFactory
import com.trendmaxx.remote.ui.screens.discovery.DiscoveryScreen
import com.trendmaxx.remote.ui.screens.discovery.DiscoveryViewModel
import com.trendmaxx.remote.ui.screens.remote.RemoteScreen
import com.trendmaxx.remote.ui.screens.remote.RemoteViewModel
import com.trendmaxx.remote.ui.screens.settings.SettingsScreen
import com.trendmaxx.remote.ui.screens.settings.SettingsViewModel

@Composable
fun AppNav(
    viewModelFactory: AppViewModelFactory,
    settingsViewModel: SettingsViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Discovery.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppDestination.Discovery.route) {
                val vm: DiscoveryViewModel = viewModel(factory = viewModelFactory)
                DiscoveryScreen(viewModel = vm)
            }
            composable(AppDestination.Remote.route) {
                val vm: RemoteViewModel = viewModel(factory = viewModelFactory)
                RemoteScreen(viewModel = vm, settingsViewModel = settingsViewModel)
            }
            composable(AppDestination.Settings.route) {
                val vm: DiscoveryViewModel = viewModel(factory = viewModelFactory)
                SettingsScreen(
                    viewModel = vm,
                    settingsViewModel = settingsViewModel,
                )
            }
        }
    }
}
