package com.grace.renthive.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.grace.renthive.model.Profile
import com.grace.renthive.navigation.ROUTES
import com.grace.renthive.utils.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var name by mutableStateOf("")
    var phone by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun login(navController: NavController, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                SupabaseConfig.client.auth.signInWith(Email) {
                    this.email = this@AuthViewModel.email
                    this.password = this@AuthViewModel.password
                }
                navController.navigate(ROUTES.Home.route) {
                    popUpTo(ROUTES.Login.route) { inclusive = true }
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Login failed"
            } finally {
                isLoading = false
            }
        }
    }

    fun signup(navController: NavController, email: String, password: String, name: String, phone: String) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()

        if (trimmedEmail.isBlank() || trimmedPassword.isBlank() || trimmedName.isBlank() || trimmedPhone.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errorMessage = "Please enter a valid email address"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // 1. Sign up user
                val userInfo = SupabaseConfig.client.auth.signUpWith(Email) {
                    this.email = trimmedEmail
                    this.password = trimmedPassword
                }
                navController.navigate(ROUTES.Login.route)
                // Get ID from the returned user info
//                val userId = userInfo?.id
//                if (userId != null) {
//                    // 2. Create profile in 'profiles' table
//                    val profile = Profile(id = userId, full_name = trimmedName, phone_number = trimmedPhone)
//                    SupabaseConfig.client.postgrest["profiles"].insert(profile)
//
//                    navController.navigate(ROUTES.Home.route) {
//                        popUpTo(ROUTES.Signup.route) { inclusive = true }
//                    }
//                } else {
//                    errorMessage = "Account created, but could not retrieve ID. Try logging in."
//                }
            } catch (e: Exception) {
                val message = e.localizedMessage ?: ""
                errorMessage = when {
                    message.contains("rate limit", ignoreCase = true) ->
                        "Too many requests. Please wait a minute and try again."
                    message.contains("already registered", ignoreCase = true) || message.contains("email_exists", ignoreCase = true) ->
                        "This email is already registered. Try logging in."
                    else -> "Signup failed: $message"
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun logout(navController: NavController) {
        viewModelScope.launch {
            try {
                SupabaseConfig.client.auth.signOut()
                email = ""
                password = ""
                navController.navigate(ROUTES.Login.route) {
                    popUpTo(0)
                }
            } catch (e: Exception) {
                // Handle logout error if necessary
            }
        }
    }
}
