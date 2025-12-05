<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Activity extends Model
{
    use HasFactory;

    protected $fillable = [
        'user_id',
        'title',
        'description',
        'type',
        'date',
        'time',
        'location',
        'priority',
        'completed',
    ];

    protected $casts = [
        'date' => 'date',
        'completed' => 'boolean',
        'created_at' => 'datetime',
        'updated_at' => 'datetime',
    ];

    protected $appends = ['is_overdue', 'formatted_date'];

    // Relación con usuario
    public function user()
    {
        return $this->belongsTo(User::class);
    }

    // Accessor: Verificar si está vencida
    public function getIsOverdueAttribute()
    {
        if ($this->completed) {
            return false;
        }
        return $this->date < now()->toDateString();
    }

    // Accessor: Fecha formateada
    public function getFormattedDateAttribute()
    {
        return $this->date->format('d/m/Y');
    }

    // Scopes para filtros comunes
    public function scopeCompleted($query)
    {
        return $query->where('completed', true);
    }

    public function scopePending($query)
    {
        return $query->where('completed', false);
    }

    public function scopeByType($query, $type)
    {
        return $query->where('type', $type);
    }

    public function scopeHighPriority($query)
    {
        return $query->where('priority', 'high');
    }

    public function scopeToday($query)
    {
        return $query->whereDate('date', now()->toDateString());
    }

    public function scopeUpcoming($query)
    {
        return $query->where('date', '>=', now()->toDateString())
                    ->orderBy('date', 'asc')
                    ->orderBy('time', 'asc');
    }
}