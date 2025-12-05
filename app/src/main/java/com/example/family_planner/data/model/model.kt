package com.example.family_planner.data.model

import java.time.LocalDate
import java.time.LocalDateTime

// User Model
data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val familyId: String? = null,
    val role: FamilyRole = FamilyRole.MEMBER,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class FamilyRole {
    ADMIN, MEMBER, CHILD
}

// Family Model
data class Family(
    val id: String = "",
    val name: String = "",
    val members: List<String> = emptyList(), // User IDs
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val inviteCode: String = ""
)

// Calendar Event Model
data class CalendarEvent(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val startDate: LocalDateTime = LocalDateTime.now(),
    val endDate: LocalDateTime = LocalDateTime.now(),
    val location: String = "",
    val createdBy: String = "", // User ID
    val assignedTo: List<String> = emptyList(), // User IDs
    val reminder: Int = 30, // minutes before
    val isAllDay: Boolean = false,
    val recurrence: RecurrenceType = RecurrenceType.NONE,
    val familyId: String = ""
)

enum class RecurrenceType {
    NONE, DAILY, WEEKLY, MONTHLY, YEARLY
}

// Task Model
data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: LocalDate? = null,
    val priority: Priority = Priority.MEDIUM,
    val status: TaskStatus = TaskStatus.PENDING,
    val assignedTo: String = "", // User ID
    val createdBy: String = "", // User ID
    val familyId: String = "",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class Priority {
    LOW, MEDIUM, HIGH, URGENT
}

enum class TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED, CANCELLED
}

// Shopping Item Model
data class ShoppingItem(
    val id: String = "",
    val name: String = "",
    val quantity: String = "",
    val category: ShoppingCategory = ShoppingCategory.OTHER,
    val isPurchased: Boolean = false,
    val addedBy: String = "", // User ID
    val familyId: String = "",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class ShoppingCategory {
    GROCERIES, HOUSEHOLD, PERSONAL, PHARMACY, OTHER
}

// Medication Model
data class Medication(
    val id: String = "",
    val name: String = "",
    val dosage: String = "",
    val frequency: String = "", // e.g., "Every 8 hours"
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val notes: String = "",
    val forUserId: String = "", // User ID
    val familyId: String = "",
    val isActive: Boolean = true,
    val reminderTimes: List<String> = emptyList() // e.g., ["08:00", "16:00", "00:00"]
)

// Location Model
data class FamilyLocation(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val category: LocationCategory = LocationCategory.OTHER,
    val addedBy: String = "", // User ID
    val familyId: String = "",
    val lastVisitedBy: String? = null,
    val lastVisitedAt: LocalDateTime? = null
)

enum class LocationCategory {
    HOME, WORK, SCHOOL, HOSPITAL, SHOPPING, RESTAURANT, GYM, OTHER
}

// Notification Model
data class NotificationModel(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: NotificationType = NotificationType.SYSTEM,
    val userId: String = "", // Recipient
    val relatedEntityId: String? = null, // Related event/task/etc
    val isRead: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class NotificationType {
    EVENT, TASK, MEDICATION, SHOPPING, LOCATION, SYSTEM
}

// Weather Model (for API integration)
data class WeatherData(
    val temperature: Double = 0.0,
    val feelsLike: Double = 0.0,
    val description: String = "",
    val humidity: Int = 0,
    val windSpeed: Double = 0.0,
    val pressure: Int = 0,
    val uvIndex: Int = 0,
    val icon: String = "",
    val location: String = "",
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class WeatherForecast(
    val date: LocalDate = LocalDate.now(),
    val maxTemp: Double = 0.0,
    val minTemp: Double = 0.0,
    val description: String = "",
    val icon: String = ""
)