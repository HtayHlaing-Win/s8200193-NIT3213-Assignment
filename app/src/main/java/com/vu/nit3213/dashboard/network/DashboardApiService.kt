package com.vu.nit3213.dashboard.network

import com.vu.nit3213.dashboard.data.DashboardResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface DashboardApiService {
    @GET("dashboard/{keypass}")
    suspend fun getDashboard(@Path("keypass") keypass: String): DashboardResponse
}
