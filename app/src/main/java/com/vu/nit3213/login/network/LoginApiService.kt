package com.vu.nit3213.login.network

import com.vu.nit3213.login.data.LoginRequest
import com.vu.nit3213.login.data.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginApiService {
    // Change endpoint to /footscray/auth, /sydney/auth, or /ort/auth based on your class location
    @POST("sydney/auth")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}
