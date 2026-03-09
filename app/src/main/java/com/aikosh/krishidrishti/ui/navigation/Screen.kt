package com.aikosh.krishidrishti.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scan : Screen("scan")
    object Result : Screen("result/{scanId}") {
        fun createRoute(scanId: Long) = "result/$scanId"
    }
    object History : Screen("history")
    object Weather : Screen("weather")
    object Encyclopedia : Screen("encyclopedia")
    object CropDetail : Screen("crop/{cropId}") {
        fun createRoute(cropId: String) = "crop/$cropId"
    }
    object Faq : Screen("faq")
    object Soil : Screen("soil")
    object SoilTest : Screen("soil_test")
    object SoilTestResult : Screen("soil_test_result")
    object Fertilizer : Screen("fertilizer")
    object Settings : Screen("settings")
}
