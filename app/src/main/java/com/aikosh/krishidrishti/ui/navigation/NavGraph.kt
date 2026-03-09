package com.aikosh.krishidrishti.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aikosh.krishidrishti.R
import com.aikosh.krishidrishti.ui.screens.encyclopedia.CropDetailScreen
import com.aikosh.krishidrishti.ui.screens.encyclopedia.EncyclopediaScreen
import com.aikosh.krishidrishti.ui.screens.faq.FaqScreen
import com.aikosh.krishidrishti.ui.screens.history.HistoryScreen
import com.aikosh.krishidrishti.ui.screens.home.HomeScreen
import com.aikosh.krishidrishti.ui.screens.scan.ScanScreen
import com.aikosh.krishidrishti.ui.screens.scan.ResultScreen
import com.aikosh.krishidrishti.ui.screens.settings.SettingsScreen
import com.aikosh.krishidrishti.ui.screens.soil.FertilizerScreen
import com.aikosh.krishidrishti.ui.screens.soil.SoilDashboardScreen
import com.aikosh.krishidrishti.ui.screens.soil.SoilTestInputScreen
import com.aikosh.krishidrishti.ui.screens.soil.SoilTestResultScreen
import com.aikosh.krishidrishti.ui.screens.weather.WeatherScreen

data class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Scan.route, R.string.nav_scan, Icons.Filled.Grass, Icons.Outlined.Grass),
    BottomNavItem(Screen.Weather.route, R.string.nav_weather, Icons.Filled.Cloud, Icons.Outlined.Cloud),
    BottomNavItem(Screen.Soil.route, R.string.nav_soil, Icons.Filled.Terrain, Icons.Outlined.Terrain),
    BottomNavItem(Screen.Settings.route, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in listOf(
        Screen.Home.route,
        Screen.Scan.route,
        Screen.Weather.route,
        Screen.Soil.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.titleResId)
                                )
                            },
                            label = { Text(stringResource(item.titleResId)) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToScan = { navController.navigate(Screen.Scan.route) },
                    onNavigateToHistory = { navController.navigate(Screen.History.route) },
                    onNavigateToWeather = { navController.navigate(Screen.Weather.route) },
                    onNavigateToSoil = { navController.navigate(Screen.Soil.route) }
                )
            }

            composable(Screen.Scan.route) {
                ScanScreen(
                    onNavigateToResult = { scanId ->
                        navController.navigate(Screen.Result.createRoute(scanId))
                    }
                )
            }

            composable(
                route = Screen.Result.route,
                arguments = listOf(navArgument("scanId") { type = NavType.LongType })
            ) { backStackEntry ->
                val scanId = backStackEntry.arguments?.getLong("scanId") ?: 0L
                ResultScreen(
                    scanId = scanId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onNavigateToResult = { scanId ->
                        navController.navigate(Screen.Result.createRoute(scanId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Weather.route) {
                WeatherScreen()
            }

            composable(Screen.Encyclopedia.route) {
                EncyclopediaScreen(
                    onNavigateToCrop = { cropId ->
                        navController.navigate(Screen.CropDetail.createRoute(cropId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.CropDetail.route,
                arguments = listOf(navArgument("cropId") { type = NavType.StringType })
            ) { backStackEntry ->
                val cropId = backStackEntry.arguments?.getString("cropId") ?: ""
                CropDetailScreen(
                    cropId = cropId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Faq.route) {
                FaqScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Soil.route) {
                SoilDashboardScreen(
                    onNavigateToSoilTest = { navController.navigate(Screen.SoilTest.route) },
                    onNavigateToFertilizer = { navController.navigate(Screen.Fertilizer.route) }
                )
            }

            composable(Screen.SoilTest.route) {
                SoilTestInputScreen(
                    onNavigateToResult = { navController.navigate(Screen.SoilTestResult.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SoilTestResult.route) {
                SoilTestResultScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Fertilizer.route) {
                FertilizerScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
