package com.example.myapplication.api

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val keypass: String? = null // Captured from the successful login
)

data class EntityResponse(
    val entities: List<Entity>,
    val entityTotal: Int
)

data class Entity(
    @SerializedName("property1") val property1: String,
    @SerializedName("property2") val property2: String,
    val description: String
)

// Models for restful-api.dev
data class ObjectResponse(
    val id: String,
    val name: String,
    val data: ObjectData?
)

data class ObjectData(
    val color: String? = null,
    val capacity: String? = null,
    val price: Double? = null,
    @SerializedName("generation") val generation: String? = null,
    @SerializedName("year") val year: Int? = null,
    @SerializedName("CPU model") val cpuModel: String? = null,
    @SerializedName("Hard disk size") val hardDiskSize: String? = null,
    @SerializedName("Strap Colour") val strapColour: String? = null,
    @SerializedName("Case Size") val caseSize: String? = null,
    @SerializedName("Description") val description: String? = null,
    @SerializedName("Screen size") val screenSize: Double? = null
)
