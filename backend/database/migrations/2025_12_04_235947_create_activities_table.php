<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('activities', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            
            // Información básica
            $table->string('title');
            $table->text('description')->nullable();
            
            // Tipo de actividad
            $table->enum('type', [
                'task',        // Tarea general
                'event',       // Evento/Cita
                'shopping',    // Lista de compras
                'medication',  // Recordatorio de medicamento
                'reminder'     // Recordatorio general
            ])->default('task');
            
            // Fecha y hora
            $table->date('date');
            $table->time('time')->nullable();
            
            // Ubicación (para eventos, citas médicas, etc.)
            $table->string('location')->nullable();
            
            // Prioridad y estado
            $table->enum('priority', ['low', 'medium', 'high'])->default('medium');
            $table->boolean('completed')->default(false);
            
            // Timestamps automáticos
            $table->timestamps();
            
            // Índices para mejorar rendimiento
            $table->index('user_id');
            $table->index('type');
            $table->index('date');
            $table->index('completed');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('activities');
    }
};