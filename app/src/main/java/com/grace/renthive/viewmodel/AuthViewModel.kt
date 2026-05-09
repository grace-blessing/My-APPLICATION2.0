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
    
    var role by mutableStateOf("TENANT") // Default role
    var currentUserProfile by mutableStateOf<Profile?>(null)

    init {
        fetchCurrentUserProfile()
    }

    fun fetchCurrentUserProfile() {
        viewModelScope.launch {
            try {
                val user = SupabaseConfig.client.auth.currentUserOrNull()
                if (user != null) {
                    val profile = SupabaseConfig.client.postgrest["profiles"]
                        .select {
                            filter {
                                eq("id", user.id)
                            }
                        }
                        .decodeSingleOrNull<Profile>()
                    currentUserProfile = profile
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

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
                    this.email = email
                    this.password = password
                }
                fetchCurrentUserProfile()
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

    fun signup(navController: NavController, email: String, password: String, name: String, phone: String, selectedRole: String) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()

        if (trimmedEmail.isBlank() || trimmedPassword.isBlank() || trimmedName.isBlank() || trimmedPhone.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                SupabaseConfig.client.auth.signUpWith(Email) {
                    this.email = trimmedEmail
                    this.password = trimmedPassword
                }
                
                // Note: In some Supabase configs, you might need to wait for email confirmation
                // but here we attempt to create the profile immediately.
                val userId = SupabaseConfig.client.auth.currentUserOrNull()?.id
                if (userId != null) {
                    val profile = Profile(
                        id = userId,
                        full_name = trimmedName,
                        phone_number = trimmedPhone,
                        role = selectedRole
                    )
                    SupabaseConfig.client.postgrest["profiles"].insert(profile)
                    
                    fetchCurrentUserProfile()
                    navController.navigate(ROUTES.Home.route) {
                        popUpTo(ROUTES.Signup.route) { inclusive = true }
                    }
                } else {
                    // If immediate signup doesn't log in, go to login
                    navController.navigate(ROUTES.Login.route)
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Signup failed"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateProfile(name: String, phone: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val userId = SupabaseConfig.client.auth.currentUserOrNull()?.id
                if (userId != null) {
                    SupabaseConfig.client.postgrest["profiles"].update(
                        {
                            set("full_name", name)
                            set("phone_number", phone)
                        }
                    ) {
                        filter { eq("id", userId) }
                    }
                    fetchCurrentUserProfile()
                    onComplete()
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage
            } finally {
                isLoading = false
            }
        }
    }

    fun logout(navController: NavController) {
        viewModelScope.launch {
            try {
                SupabaseConfig.client.auth.signOut()
                currentUserProfile = null
                navController.navigate(ROUTES.Login.route) {
                    popUpTo(0)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
