package com.example.trackerapp

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.trackerapp.components.TopBar
import com.example.trackerapp.permisiion.rememberLocationPermissionRequester
import com.example.trackerapp.screens.HomeScreen
import com.example.trackerapp.screens.LoginScreen
import com.example.trackerapp.screens.SettingsScreen
import com.example.trackerapp.screens.TrackerScreen

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(vm: TrackerViewModel, navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: Routes.LOGIN

    // Send the user to login/home whenever the login state changes.
    LaunchedEffect(vm.isLoggedIn) {
        val target = if (vm.isLoggedIn) Routes.HOME else Routes.LOGIN
        if (navController.currentDestination?.route != target) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val requestAndStart = rememberLocationPermissionRequester(
        context = context,
        onGranted = {
            vm.startTracking()
            if (!vm.isTracking) {
                Toast.makeText(context, "Turn on device location (GPS) first", Toast.LENGTH_LONG).show()
            }
        },
        onDenied = {
            Toast.makeText(context, "Location permission is required to track", Toast.LENGTH_LONG).show()
        }
    )

    val title = when (route) {
        Routes.HISTORY -> "History"
        Routes.SETTINGS -> "Settings"
        else -> "Tracker"
    }

    Scaffold(
        topBar = {
            if (route != Routes.LOGIN) {
                TopBar(
                    title = title,
                    onBack = if (route == Routes.HOME) null else ({ navController.popBackStack() })
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (vm.isLoggedIn) Routes.HOME else Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(onLogin = { vm.login(it) })
            }
            composable(Routes.HOME) {
                HomeScreen(
                    userName = vm.userName,
                    isTracking = vm.isTracking,
                    latitude = vm.latitude,
                    longitude = vm.longitude,
                    battery = vm.battery,
                    onStart = requestAndStart,
                    onStop = { vm.stopTracking() },
                    onHistory = { navController.navigate(Routes.HISTORY) },
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                    onSos = {
                        val text = vm.triggerSos()
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(send, "Send SOS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                )
            }
            composable(Routes.HISTORY) { TrackerScreen(history = vm.history) }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    intervalSeconds = vm.intervalSeconds,
                    onIntervalChange = { vm.setInterval(it) },
                    onClearHistory = { vm.clearHistory() },
                    onLogout = { vm.logout() }
                )
            }
        }
    }
}
