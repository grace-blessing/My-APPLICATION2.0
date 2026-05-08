package com.grace.renthive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.grace.renthive.navigation.ROUTES
import com.grace.renthive.utils.SupabaseConfig
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(key1 = true) {
        delay(2000)
        val session = SupabaseConfig.client.auth.currentSessionOrNull()
        if (session != null) {
            navController.navigate(ROUTES.Home.route) {
                popUpTo(ROUTES.Splash.route) { inclusive = true }
            }
        } else {
            navController.navigate(ROUTES.Onboarding.route) {
                popUpTo(ROUTES.Splash.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = "Logo",
            modifier = Modifier.size(120.dp),
            tint = Color.White
        )
    }
}
