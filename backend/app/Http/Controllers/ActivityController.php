<?php

namespace App\Http\Controllers;

use App\Models\Activity;
use Illuminate\Http\Request;
use Illuminate\Validation\ValidationException;

class ActivityController extends Controller
{
    /**
     * Display a listing of activities (INDEX)
     */
    public function index(Request $request)
    {
        try {
            $activities = $request->user()
                ->activities()
                ->orderBy('date', 'desc')
                ->orderBy('time', 'desc')
                ->get();

            return response()->json([
                'success' => true,
                'message' => 'Actividades obtenidas exitosamente',
                'data' => $activities
            ], 200);

        } catch (\Exception $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error al obtener actividades',
                'error' => $e->getMessage()
            ], 500);
        }
    }

    /**
     * Store a newly created activity (STORE)
     */
    public function store(Request $request)
    {
        try {
            $validated = $request->validate([
                'title' => 'required|string|max:255',
                'description' => 'nullable|string',
                'type' => 'required|in:task,event,shopping,medication,reminder',
                'date' => 'required|date',
                'time' => 'nullable|date_format:H:i',
                'location' => 'nullable|string|max:255',
                'priority' => 'required|in:low,medium,high',
                'completed' => 'boolean',
            ]);

            $activity = $request->user()->activities()->create($validated);

            return response()->json([
                'success' => true,
                'message' => 'Actividad creada exitosamente',
                'data' => $activity
            ], 201);

        } catch (ValidationException $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error de validación',
                'errors' => $e->errors()
            ], 422);
        } catch (\Exception $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error al crear actividad',
                'error' => $e->getMessage()
            ], 500);
        }
    }

    /**
     * Display the specified activity (SHOW)
     */
    public function show(Request $request, $id)
    {
        try {
            $activity = $request->user()->activities()->findOrFail($id);

            return response()->json([
                'success' => true,
                'message' => 'Actividad obtenida exitosamente',
                'data' => $activity
            ], 200);

        } catch (\Illuminate\Database\Eloquent\ModelNotFoundException $e) {
            return response()->json([
                'success' => false,
                'message' => 'Actividad no encontrada',
            ], 404);
        } catch (\Exception $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error al obtener actividad',
                'error' => $e->getMessage()
            ], 500);
        }
    }

    /**
     * Update the specified activity (UPDATE)
     */
    public function update(Request $request, $id)
    {
        try {
            $activity = $request->user()->activities()->findOrFail($id);

            $validated = $request->validate([
                'title' => 'sometimes|required|string|max:255',
                'description' => 'nullable|string',
                'type' => 'sometimes|required|in:task,event,shopping,medication,reminder',
                'date' => 'sometimes|required|date',
                'time' => 'nullable|date_format:H:i',
                'location' => 'nullable|string|max:255',
                'priority' => 'sometimes|required|in:low,medium,high',
                'completed' => 'boolean',
            ]);

            $activity->update($validated);

            return response()->json([
                'success' => true,
                'message' => 'Actividad actualizada exitosamente',
                'data' => $activity->fresh()
            ], 200);

        } catch (\Illuminate\Database\Eloquent\ModelNotFoundException $e) {
            return response()->json([
                'success' => false,
                'message' => 'Actividad no encontrada',
            ], 404);
        } catch (ValidationException $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error de validación',
                'errors' => $e->errors()
            ], 422);
        } catch (\Exception $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error al actualizar actividad',
                'error' => $e->getMessage()
            ], 500);
        }
    }

    /**
     * Remove the specified activity (DESTROY)
     */
    public function destroy(Request $request, $id)
    {
        try {
            $activity = $request->user()->activities()->findOrFail($id);
            $activity->delete();

            return response()->json([
                'success' => true,
                'message' => 'Actividad eliminada exitosamente',
            ], 200);

        } catch (\Illuminate\Database\Eloquent\ModelNotFoundException $e) {
            return response()->json([
                'success' => false,
                'message' => 'Actividad no encontrada',
            ], 404);
        } catch (\Exception $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error al eliminar actividad',
                'error' => $e->getMessage()
            ], 500);
        }
    }
}