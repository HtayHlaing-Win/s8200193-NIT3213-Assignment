package com.vu.nit3213.login.data

import com.vu.nit3213.login.network.LoginApiService
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val loginApiService: LoginApiService
) {
    suspend fun login(username: String, password: String): LoginResponse {
        return loginApiService.login(LoginRequest(username, password))
    }
}
