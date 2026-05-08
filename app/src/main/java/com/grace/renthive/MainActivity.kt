package com.grace.renthive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.grace.renthive.navigation.AppNavigation
import com.grace.renthive.ui.theme.RentHiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RentHiveTheme {
                AppNavigation()
            }
        }
    }
}
