package com.vu.nit3213.dashboard.data

import com.vu.nit3213.dashboard.network.DashboardApiService
import javax.inject.Inject

class DashboardRepository @Inject constructor(
    private val dashboardApiService: DashboardApiService
) {
    /**
     * Fetches the dashboard entities and maps each raw Map<String,String> to an Entity,
     * separating out the "description" field from the remaining summary properties.
     */
    suspend fun getDashboardEntities(keypass: String): List<Entity> {
        val response = dashboardApiService.getDashboard(keypass)
        return response.entities.map { raw ->
            val description = raw["description"]
            val props = raw.filterKeys { it != "description" }
            Entity(description = description, properties = props)
        }
    }
}
