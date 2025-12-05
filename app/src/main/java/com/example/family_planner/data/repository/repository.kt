package com.example.family_planner.data.repository

import android.content.Context
import com.example.family_planner.data.local.TokenManager
import com.example.family_planner.data.models.*
import com.example.family_planner.data.network.RetrofitClient
import kotlinx.coroutines.flow.firstOrNull

class FamilyPlannerRepository(context: Context) {

    private val apiService = RetrofitClient.apiService
    private val tokenManager = TokenManager(context)

    // ==================== AUTH ====================

    suspend fun register(name: String, email: String, password: String, passwordConfirmation: String): Result<AuthData> {
        return try {
            val request = RegisterRequest(name, email, password, passwordConfirmation)
            val response = apiService.register(request)

            if (response.isSuccessful && response.body()?.success == true) {
                val authData = response.body()!!.data!!
                // Guardar token y datos de usuario
                tokenManager.saveToken(authData.token)
                tokenManager.saveUserData(authData.user.name, authData.user.email)
                Result.success(authData)
            } else {
                val errorMessage = response.body()?.message ?: "Error al registrar usuario"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<AuthData> {
        return try {
            val request = LoginRequest(email, password)
            val response = apiService.login(request)

            if (response.isSuccessful && response.body()?.success == true) {
                val authData = response.body()!!.data!!
                // Guardar token y datos de usuario
                tokenManager.saveToken(authData.token)
                tokenManager.saveUserData(authData.user.name, authData.user.email)
                Result.success(authData)
            } else {
                val errorMessage = response.body()?.message ?: "Credenciales incorrectas"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Boolean> {
        return try {
            val token = "Bearer ${tokenManager.getToken().firstOrNull()}"
            val response = apiService.logout(token)

            if (response.isSuccessful) {
                tokenManager.clearAll()
                Result.success(true)
            } else {
                Result.failure(Exception("Error al cerrar sesión"))
            }
        } catch (e: Exception) {
            tokenManager.clearAll() // Limpiar localmente aunque falle la petición
            Result.failure(e)
        }
    }

    // ==================== ACTIVITIES CRUD ====================

    suspend fun getActivities(): Result<List<Activity>> {
        return try {
            val token = "Bearer ${tokenManager.getToken().firstOrNull()}"
            val response = apiService.getActivities(token)

            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.error ?: "Error al obtener actividades"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getActivity(id: Int): Result<Activity> {
        return try {
            val token = "Bearer ${tokenManager.getToken().firstOrNull()}"
            val response = apiService.getActivity(token, id)

            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Error al obtener actividad"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createActivity(activity: ActivityRequest): Result<Activity> {
        return try {
            val token = "Bearer ${tokenManager.getToken().firstOrNull()}"
            val response = apiService.createActivity(token, activity)

            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                val errorMessage = response.body()?.message ?: "Error al crear actividad"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateActivity(id: Int, activity: ActivityRequest): Result<Activity> {
        return try {
            val token = "Bearer ${tokenManager.getToken().firstOrNull()}"
            val response = apiService.updateActivity(token, id, activity)

            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Error al actualizar actividad"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteActivity(id: Int): Result<Boolean> {
        return try {
            val token = "Bearer ${tokenManager.getToken().firstOrNull()}"
            val response = apiService.deleteActivity(token, id)

            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Error al eliminar actividad"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== TOKEN ====================

    fun getToken() = tokenManager.getToken()
    fun getUserName() = tokenManager.getUserName()
    fun getUserEmail() = tokenManager.getUserEmail()
}