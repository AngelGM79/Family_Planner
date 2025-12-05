package com.example.family_planner.data.models

import com.google.gson.annotations.SerializedName

// ==================== AUTH MODELS ====================

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: AuthData? = null,
    val errors: Map<String, List<String>>? = null,
    val error: String? = null
)

data class AuthData(
    val user: User,
    val token: String
)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

// ==================== ACTIVITY MODELS ====================

data class Activity(
    val id: Int? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    val title: String,
    val description: String? = null,
    val type: String, // task, event, shopping, medication, reminder
    val date: String, // YYYY-MM-DD
    val time: String? = null, // HH:MM
    val location: String? = null,
    val priority: String, // low, medium, high
    val completed: Boolean = false,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class ActivityRequest(
    val title: String,
    val description: String? = null,
    val type: String,
    val date: String,
    val time: String? = null,
    val location: String? = null,
    val priority: String,
    val completed: Boolean = false
)

data class ActivityResponse(
    val success: Boolean,
    val message: String,
    val data: Activity? = null,
    val errors: Map<String, List<String>>? = null,
    val error: String? = null
)

data class ActivitiesResponse(
    val success: Boolean,
    val message: String,
    val data: List<Activity>? = null,
    val error: String? = null
)

data class MessageResponse(
    val success: Boolean,
    val message: String,
    val error: String? = null
)

// ==================== UI STATE ====================

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}