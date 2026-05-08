package com.grace.renthive.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.grace.renthive.ui.screens.*
import com.grace.renthive.viewmodel.AuthViewModel
import com.grace.renthive.viewmodel.PropertyViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val propertyViewModel: PropertyViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = ROUTES.Splash.route
    ) {
        composable(ROUTES.Splash.route) { SplashScreen(navController) }
        composable(ROUTES.Onboarding.route) { OnboardingScreen(navController) }
        composable(ROUTES.Login.route) { LoginScreen(navController, authViewModel) }
        composable(ROUTES.Signup.route) { SignupScreen(navController, authViewModel) }
        composable(ROUTES.ForgotPassword.route) { ForgotPasswordScreen(navController) }
        composable(ROUTES.Home.route) { HomeScreen(navController, propertyViewModel, authViewModel) }
        composable(ROUTES.Map.route) { MapScreen(navController, propertyViewModel) }
        composable(ROUTES.AddProperty.route) { AddPropertyScreen(navController, propertyViewModel) }
        composable(
            route = ROUTES.PropertyDetails.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")
            val property = propertyViewModel.properties.find { it.id == propertyId }
            if (property != null) {
                PropertyDetailsScreen(navController, property)
            }
        }
    }
}
