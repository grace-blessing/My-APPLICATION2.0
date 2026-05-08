package com.grace.renthive.navigation

sealed class ROUTES(val route: String) {
    data object Splash : ROUTES("splash")
    data object Onboarding : ROUTES("onboarding")
    data object Login : ROUTES("login")
    data object Signup : ROUTES("signup")
    data object ForgotPassword : ROUTES("forgot_password")
    data object Home : ROUTES("home")
    data object Map : ROUTES("map_screen")
    data object AddProperty : ROUTES("add_property")
    data object PropertyDetails : ROUTES("property_details/{propertyId}") {
        fun createRoute(propertyId: String) = "property_details/$propertyId"
    }
}
