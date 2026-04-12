package com.vu.nit3213.dashboard.data

import android.os.Parcelable
import com.squareup.moshi.Json
import kotlinx.parcelize.Parcelize

@Parcelize
data class Entity(
    @Json(name = "description") val description: String? = null,
    // Remaining fields stored as a flat map after parsing
    val properties: Map<String, String> = emptyMap()
) : Parcelable

data class DashboardResponse(
    @Json(name = "entities") val entities: List<Map<String, String>>,
    @Json(name = "entityTotal") val entityTotal: Int
)
