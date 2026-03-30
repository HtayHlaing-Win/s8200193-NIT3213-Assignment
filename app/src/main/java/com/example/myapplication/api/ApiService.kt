package com.example.myapplication.api

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("sydney/auth")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("dashboard/{keypass}")
    suspend fun getEntities(
        @Path("keypass") keypass: String
    ): Response<EntityResponse>


    // restful-api.dev endpoints
    @GET("objects")
    suspend fun getAllObjects(): Response<List<ObjectResponse>>

    @GET("objects/{id}")
    suspend fun getObjectById(@Path("id") id: String): Response<ObjectResponse>

    @POST("objects")
    suspend fun addObject(@Body body: ObjectResponse): Response<ObjectResponse>

    @PUT("objects/{id}")
    suspend fun updateObject(@Path("id") id: String, @Body body: ObjectResponse): Response<ObjectResponse>

    @DELETE("objects/{id}")
    suspend fun deleteObject(@Path("id") id: String): Response<Void>
}
