package com.grace.renthive.repository

import com.grace.renthive.model.Property
import com.grace.renthive.utils.SupabaseConfig
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PropertyRepository {
    suspend fun getAllProperties(): List<Property> {
        return try {
            SupabaseConfig.client.postgrest["properties"]
                .select()
                .decodeList<Property>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Real-time flow for properties
    fun getPropertiesFlow(): Flow<List<Property>> {
        val channel = SupabaseConfig.client.channel("properties-channel")
        
        val flow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "properties"
        }.map { getAllProperties() }

        // Start the subscription in a background scope
        CoroutineScope(Dispatchers.IO).launch {
            try {
                channel.subscribe()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        return flow
    }

    suspend fun searchProperties(query: String): List<Property> {
        // Simple search logic using Supabase filter
        return SupabaseConfig.client.postgrest["properties"]
            .select {
                filter {
                    or {
                        ilike("title", "%$query%")
                        ilike("location_name", "%$query%")
                    }
                }
            }
            .decodeList<Property>()
    }

    suspend fun insertProperty(property: Property) {
        SupabaseConfig.client.postgrest["properties"].insert(property)
    }
}
