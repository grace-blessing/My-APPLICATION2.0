package com.grace.renthive.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grace.renthive.model.Property
import com.grace.renthive.repository.PropertyRepository
import com.grace.renthive.utils.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch

class PropertyViewModel : ViewModel() {
    private val repository = PropertyRepository()
    
    var properties by mutableStateOf<List<Property>>(emptyList())
        private set
        
    var filteredProperties by mutableStateOf<List<Property>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    init {
        loadProperties()
        observeProperties()
    }

    fun loadProperties() {
        viewModelScope.launch {
            isLoading = true
            try {
                properties = repository.getAllProperties()
                filteredProperties = properties
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    private fun observeProperties() {
        viewModelScope.launch {
            try {
                repository.getPropertiesFlow().collect { updatedList ->
                    properties = updatedList
                    filteredProperties = updatedList
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addProperty(property: Property, onComplete: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                repository.insertProperty(property)
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                filteredProperties = if (query.isEmpty()) {
                    properties
                } else {
                    repository.searchProperties(query)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            isLoading = true
            try {
                val user = SupabaseConfig.client.auth.currentUserOrNull()
                if (user != null) {
                    val sample = Property(
                        landlord_id = user.id,
                        title = "Luxury 3 Bedroom Apartment",
                        description = "Spacious apartment with modern finishes, 24/7 security, and a balcony with a view of the city.",
                        price = 85000.0,
                        location_name = "Kilimani, Nairobi",
                        latitude = -1.2921,
                        longitude = 36.7846,
                        image_url = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=800",
                        category = "Apartment",
                        landlord_name = "Grace Wanjiku",
                        landlord_phone = "0712345678"
                    )
                    repository.insertProperty(sample)
                    loadProperties() // Refresh the list
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun uploadImage(fileName: String, byteArray: ByteArray): String? {
        return try {
            val bucket = SupabaseConfig.client.storage.from("property-images")
            bucket.upload(path = fileName, data = byteArray) {
                upsert = true
            }
            bucket.publicUrl(fileName)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
