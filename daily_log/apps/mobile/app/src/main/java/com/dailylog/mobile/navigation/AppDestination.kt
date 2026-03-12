package com.dailylog.mobile.navigation

sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object ForgotPassword : AppDestination("forgot-password")
    data object SignupStep1 : AppDestination("signup-step-1")
    data object SignupStep2 : AppDestination("signup-step-2")
    data object Checkin : AppDestination("checkin")
    data object Result : AppDestination("result")
}
