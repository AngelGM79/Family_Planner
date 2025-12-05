package com.example.family_planner.data.network

import com.example.family_planner.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== AUTH ====================

    @POST(ApiConstants.REGISTER)
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST(ApiConstants.LOGIN)
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST(ApiConstants.LOGOUT)
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<MessageResponse>

    @GET(ApiConstants.USER)
    suspend fun getUser(
        @Header("Authorization") token: String
    ): Response<AuthResponse>

    // ==================== ACTIVITIES CRUD ====================

    @GET(ApiConstants.ACTIVITIES)
    suspend fun getActivities(
        @Header("Authorization") token: String
    ): Response<ActivitiesResponse>

    @GET("${ApiConstants.ACTIVITIES}/{id}")
    suspend fun getActivity(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ActivityResponse>

    @POST(ApiConstants.ACTIVITIES)
    suspend fun createActivity(
        @Header("Authorization") token: String,
        @Body activity: ActivityRequest
    ): Response<ActivityResponse>

    @PUT("${ApiConstants.ACTIVITIES}/{id}")
    suspend fun updateActivity(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body activity: ActivityRequest
    ): Response<ActivityResponse>

    @DELETE("${ApiConstants.ACTIVITIES}/{id}")
    suspend fun deleteActivity(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<MessageResponse>
}