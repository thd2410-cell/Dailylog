package com.dailylog.mobile.navigation

sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object ForgotPassword : AppDestination("forgot-password")
    data object SignupStep1 : AppDestination("signup-step-1")
    data object SignupStep2 : AppDestination("signup-step-2")
    data object SignupStep3 : AppDestination("signup-step-3")
    data object SignupStep4 : AppDestination("signup-step-4")
    data object SignupStep5 : AppDestination("signup-step-5")
    data object SignupStep6 : AppDestination("signup-step-6")
    data object SignupStep7 : AppDestination("signup-step-7")
    data object Checkin : AppDestination("checkin")
    data object Result : AppDestination("result")
}
