package com.vu.nit3213.login.data

import com.squareup.moshi.Json

data class LoginRequest(
    @Json(name = "username") val username: String,
    @Json(name = "password") val password: String
)

data class LoginResponse(
    @Json(name = "keypass") val keypass: String
)
