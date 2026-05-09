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
                val userId = user?.id ?: "00000000-0000-0000-0000-000000000000"
                
                val baseUrl = "https://kzrpycixlrvqsjcuhxwr.supabase.co/storage/v1/object/public/property-images"
                
                val samples = listOf(
                    Property(
                        landlord_id = userId,
                        title = "Modern Apartment",
                        description = "Luxury living in the heart of the city.",
                        price = 45000.0,
                        location_name = "Westlands, Nairobi",
                        latitude = -1.2633,
                        longitude = 36.8045,
                        image_url = "$baseUrl/appartment.jpg",
                        category = "Apartment",
                        landlord_name = "Grace",
                        landlord_phone = "0712345678"
                    ),
                    Property(
                        landlord_id = userId,
                        title = "Cozy Bedsitter",
                        description = "Affordable and close to the university.",
                        price = 12000.0,
                        location_name = "Ruiru, Kiambu",
                        latitude = -1.1471,
                        longitude = 36.9610,
                        image_url = "$baseUrl/bedsitter.jpg",
                        category = "Bedsitter",
                        landlord_name = "Grace",
                        landlord_phone = "0712345678"
                    ),
                    Property(
                        landlord_id = userId,
                        title = "Executive Villa",
                        description = "Spacious villa with a private garden.",
                        price = 150000.0,
                        location_name = "Karen, Nairobi",
                        latitude = -1.3323,
                        longitude = 36.7115,
                        image_url = "$baseUrl/villa.jpg",
                        category = "Villa",
                        landlord_name = "Grace",
                        landlord_phone = "0712345678"
                    )
                )

                samples.forEach { repository.insertProperty(it) }
                loadProperties()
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
