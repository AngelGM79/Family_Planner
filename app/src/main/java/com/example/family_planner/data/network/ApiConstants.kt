package com.example.family_planner.data.network

object ApiConstants {
    // IMPORTANTE: Cambiar esta IP por la tuya si es diferente
    const val BASE_URL = "http://192.168.1.68:8000/api/"

    // Endpoints
    const val REGISTER = "register"
    const val LOGIN = "login"
    const val LOGOUT = "logout"
    const val USER = "user"
    const val ACTIVITIES = "activities"

    // Timeout
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
}