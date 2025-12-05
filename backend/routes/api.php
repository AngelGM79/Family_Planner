<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\AuthController;
use App\Http\Controllers\ActivityController;
use App\Models\User;
use App\Models\Activity;
use App\Models\LoginHistory;

// ---------------------------------------------------------
// RUTAS PÚBLICAS (SIN AUTENTICACIÓN)
// ---------------------------------------------------------

// Registrar usuario
Route::post('/register', [AuthController::class, 'register']);

// Iniciar sesión
Route::post('/login', [AuthController::class, 'login']);

// Ver todos los usuarios registrados
Route::get('/users', function () {
    return User::all();
});

// Ver todas las activities (⭐ OPCIÓN 1 — Ruta pública)
Route::get('/all-activities', function () {
    return Activity::all();
});

// Ver todos los registros de login si existe la tabla
Route::get('/logins', function () {
    if (!class_exists(LoginHistory::class)) {
        return response()->json(['error' => 'No existe el modelo LoginHistory'], 404);
    }
    return LoginHistory::all();
});

// ---------------------------------------------------------
// RUTAS PROTEGIDAS (REQUIEREN AUTENTICACIÓN SANCTUM)
// ---------------------------------------------------------

Route::middleware('auth:sanctum')->group(function () {

    // Cerrar sesión
    Route::post('/logout', [AuthController::class, 'logout']);

    // Información del usuario autenticado
    Route::get('/user', [AuthController::class, 'user']);

    // CRUD completo de activities
    Route::apiResource('activities', ActivityController::class);
});
