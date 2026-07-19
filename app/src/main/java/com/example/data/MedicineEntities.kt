package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarColorHex: String,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileId: Int,
    val name: String,
    val dosage: String,
    val quantityPerDose: Float,
    val category: String, // "Medicamento", "Antibiótico", "Anticoncepcional", "Vitamina", "Suplemento", "Outro"
    val colorHex: String,
    val notes: String = "",
    val frequencyType: String, // "QUICK" (6/6h, etc), "DAILY_TIMES" (1x, 2x, etc), "CUSTOM"
    val frequencyValue: String, // e.g., "6" for 6h, "8" for 8h, "12" for 12h, "24" for 24h, or specific hour strings
    val timesPerDay: Int = 1,
    val durationType: String, // "CONTINUOUS", "DAYS", "UNTIL_CANCEL"
    val durationDays: Int = 0, // e.g. 7 days
    val startDate: Long, // timestamp
    val endDate: Long? = null,
    // Birth Control Details
    val birthControlMode: String = "NONE", // "NONE", "CONTINUOUS", "PACK_21_7", "PACK_24_4", "PACK_28"
    val currentPackDay: Int = 1,
    // Stock Info
    val initialStock: Float = 0f,
    val currentStock: Float = 0f,
    val stockThreshold: Float = 5f,
    // Prescription Expiry
    val prescriptionExpiryDate: Long? = null,
    // Meals Aligned Info
    val foodRelation: String = "INDEPENDENT" // "BEFORE_MEALS", "DURING_MEALS", "AFTER_MEALS", "INDEPENDENT"
)

@Entity(tableName = "dose_records")
data class DoseRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileId: Int,
    val medicineId: Int,
    val medicineName: String,
    val dosage: String,
    val colorHex: String,
    val status: String, // "TAKEN" (Já tomei), "SNOOZED" (Adiado), "SKIPPED" (Pulado), "MISSED" (Esquecido)
    val expectedTime: Long, // expected schedule timestamp
    val takenTime: Long? = null, // actual taken timestamp
    val delayMinutes: Int = 0
)
