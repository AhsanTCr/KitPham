package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

data class DrugInteractionInfo(
    val target: String,
    val severity: String, // "HIGH", "MODERATE", "LOW"
    val detail: String
)

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey val id: String,
    val genericName: String,
    val brandNames: String,
    val manufacturer: String,
    val category: String,
    val usedFor: String,
    val usedForUr: String,
    val bodyZonesCsv: String,
    val recommendedDose: String,
    val mgPerKg: Double,
    val adultDoseMg: Double,
    val maxDailyMg: Double,
    val sideEffects: String,
    val warnings: String,
    val prescriptionRequired: Boolean,
    val storage: String,
    val interactionsJson: String,
    val rating: Double,
    val ratingCount: Int,
    val searchCount: Int
) {
    val bodyZones: List<String>
        get() = bodyZonesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val warningList: List<String>
        get() = warnings.split(";").map { it.trim() }.filter { it.isNotEmpty() }

    val warningCount: Int
        get() = warningList.size
}

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val memberName: String,
    val memberRelation: String,
    val medicineName: String,
    val dosage: String,
    val hour: Int,
    val minute: Int,
    val frequency: String, // "DAILY" or "WEEKLY"
    val daysOfWeekCsv: String, // e.g., "1,2,3,4,5,6,7"
    val active: Boolean,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val daysOfWeek: List<Int>
        get() = daysOfWeekCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
}

@Entity(tableName = "user_ratings")
data class UserRatingEntity(
    @PrimaryKey val medicineId: String,
    val rating: Int,
    val note: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)
