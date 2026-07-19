package com.example.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MedicineViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = MedicineRepository(database.medicineDao())

    // Observables from Database
    val allProfiles: StateFlow<List<ProfileEntity>> = repository.allProfiles.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentProfile: StateFlow<ProfileEntity?> = repository.currentProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Dynamic Lists based on Current Profile
    private val _medicines = MutableStateFlow<List<MedicineEntity>>(emptyList())
    val medicines: StateFlow<List<MedicineEntity>> = _medicines.asStateFlow()

    private val _doseRecords = MutableStateFlow<List<DoseRecordEntity>>(emptyList())
    val doseRecords: StateFlow<List<DoseRecordEntity>> = _doseRecords.asStateFlow()

    // Theme Preference (null = system, false = light, true = black/dark)
    private val sharedPrefs = application.getSharedPreferences("hora_do_remedio_prefs", android.content.Context.MODE_PRIVATE)
    private val _userThemePreference = MutableStateFlow<Boolean?>(
        if (sharedPrefs.contains("dark_theme")) {
            sharedPrefs.getBoolean("dark_theme", false)
        } else {
            null
        }
    )
    val userThemePreference: StateFlow<Boolean?> = _userThemePreference.asStateFlow()

    // Google Login Preference
    private val _isUserLoggedIn = MutableStateFlow(sharedPrefs.getBoolean("is_logged_in", false))
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _loggedInUserName = MutableStateFlow(sharedPrefs.getString("logged_in_name", ""))
    val loggedInUserName: StateFlow<String?> = _loggedInUserName.asStateFlow()

    private val _loggedInUserEmail = MutableStateFlow(sharedPrefs.getString("logged_in_email", ""))
    val loggedInUserEmail: StateFlow<String?> = _loggedInUserEmail.asStateFlow()

    fun loginWithGoogle(email: String, name: String) {
        viewModelScope.launch {
            sharedPrefs.edit().apply {
                putBoolean("is_logged_in", true)
                putString("logged_in_email", email)
                putString("logged_in_name", name)
                apply()
            }
            _isUserLoggedIn.value = true
            _loggedInUserEmail.value = email
            _loggedInUserName.value = name
            
            // Auto sync silently
            triggerSync()
        }
    }

    fun logout() {
        viewModelScope.launch {
            sharedPrefs.edit().apply {
                putBoolean("is_logged_in", false)
                putString("logged_in_email", "")
                putString("logged_in_name", "")
                apply()
            }
            _isUserLoggedIn.value = false
            _loggedInUserEmail.value = ""
            _loggedInUserName.value = ""
        }
    }

    fun setThemePreference(isDark: Boolean?) {
        _userThemePreference.value = isDark
        sharedPrefs.edit().apply {
            if (isDark == null) {
                remove("dark_theme")
            } else {
                putBoolean("dark_theme", isDark)
            }
            apply()
        }
    }

    // Screen State & Alerts
    var activeAlarmMedicine by mutableStateOf<MedicineEntity?>(null)
    var isAlarmSoundPlaying by mutableStateOf(false)
    var showLowStockAlert by mutableStateOf<MedicineEntity?>(null)
    var showSyncSuccessAlert by mutableStateOf(false)
    var prescriptionWarnings by mutableStateOf<List<String>>(emptyList())

    // Active Profile ID tracking
    private var activeProfileId: Int = -1

    // Sound Beeper Task
    private var alarmJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    // Countdown state for Dashboard
    var countdownText by mutableStateOf("Sem doses pendentes")
    var nextDueMedicineName by mutableStateOf("")
    var nextDueTimeText by mutableStateOf("")
    var medicinesRemainingCount by mutableStateOf(0)

    init {
        // Initialize Default Profile and listen to updates
        viewModelScope.launch {
            repository.allProfiles.collect { profilesList ->
                if (profilesList.isEmpty()) {
                    // Seed initial main profile and some popular Brazilian medications
                    val defaultProfileId = repository.insertProfile(
                        ProfileEntity(name = "Meu Perfil", avatarColorHex = "0xFF00796B", isCurrentUser = true)
                    ).toInt()
                    activeProfileId = defaultProfileId
                    seedSampleMedications(defaultProfileId)
                    observeProfileData(defaultProfileId)
                } else {
                    val current = profilesList.find { it.isCurrentUser } ?: profilesList.first()
                    if (current.id != activeProfileId) {
                        activeProfileId = current.id
                        observeProfileData(activeProfileId)
                    }
                }
            }
        }

        // Start local countdown and alarm checker loop
        startAlarmAndCountdownLoop()
    }

    private fun observeProfileData(profileId: Int) {
        viewModelScope.launch {
            repository.getMedicinesByProfile(profileId).collect { meds ->
                _medicines.value = meds
                checkPrescriptionExpirations(meds)
                updateRemainingMedicinesCount(meds)
                triggerSync()
            }
        }
        viewModelScope.launch {
            repository.getDoseRecordsByProfile(profileId).collect { records ->
                _doseRecords.value = records
                triggerSync()
            }
        }
    }

    // Seed realistic Brazilian medication list for Demo
    private suspend fun seedSampleMedications(profileId: Int) {
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        // Amoxicilina - Antibiótico, 8/8h por 7 dias
        repository.insertMedicine(
            MedicineEntity(
                profileId = profileId,
                name = "Amoxicilina 500mg",
                dosage = "1 Cápsula",
                quantityPerDose = 1f,
                category = "Antibiótico",
                colorHex = "0xFFEF4444",
                notes = "Tomar junto com alimentos",
                frequencyType = "QUICK",
                frequencyValue = "8",
                durationType = "DAYS",
                durationDays = 7,
                startDate = now,
                initialStock = 21f,
                currentStock = 18f,
                stockThreshold = 5f,
                prescriptionExpiryDate = now + (30 * oneDay),
                foodRelation = "DURING_MEALS"
            )
        )

        // Losartana - Uso contínuo, 1 vez ao dia
        repository.insertMedicine(
            MedicineEntity(
                profileId = profileId,
                name = "Losartana Potássica 500mg",
                dosage = "1 Comprimido",
                quantityPerDose = 1f,
                category = "Medicamento",
                colorHex = "0xFF3B82F6",
                notes = "Controle de Pressão",
                frequencyType = "QUICK",
                frequencyValue = "24",
                durationType = "CONTINUOUS",
                startDate = now,
                initialStock = 60f,
                currentStock = 45f,
                stockThreshold = 10f,
                foodRelation = "BEFORE_MEALS"
            )
        )

        // Vitamina D - Suplemento, 1 vez ao dia, com refeição
        repository.insertMedicine(
            MedicineEntity(
                profileId = profileId,
                name = "Vitamina D3 2000UI",
                dosage = "1 Gota",
                quantityPerDose = 1f,
                category = "Vitamina",
                colorHex = "0xFFF59E0B",
                notes = "Melhora a imunidade",
                frequencyType = "DAILY_TIMES",
                frequencyValue = "1",
                durationType = "CONTINUOUS",
                startDate = now,
                initialStock = 120f,
                currentStock = 4f, // low stock trigger
                stockThreshold = 10f,
                foodRelation = "AFTER_MEALS"
            )
        )

        // Anticoncepcional - Cartela 21+7
        repository.insertMedicine(
            MedicineEntity(
                profileId = profileId,
                name = "Selene (Anticoncepcional)",
                dosage = "1 Drágea",
                quantityPerDose = 1f,
                category = "Anticoncepcional",
                colorHex = "0xFFEC4899",
                notes = "Tomar sempre no mesmo horário",
                frequencyType = "QUICK",
                frequencyValue = "24",
                durationType = "CONTINUOUS",
                startDate = now - (15 * oneDay), // Day 15 of cycle
                birthControlMode = "PACK_21_7",
                currentPackDay = 15,
                initialStock = 21f,
                currentStock = 7f,
                stockThreshold = 3f,
                foodRelation = "INDEPENDENT"
            )
        )

        // Seed some history records
        for (i in 1..4) {
            repository.insertDoseRecord(
                DoseRecordEntity(
                    profileId = profileId,
                    medicineId = 2,
                    medicineName = "Losartana Potássica 500mg",
                    dosage = "1 Comprimido",
                    colorHex = "0xFF3B82F6",
                    status = "TAKEN",
                    expectedTime = now - (i * oneDay),
                    takenTime = now - (i * oneDay) + 5000,
                    delayMinutes = 0
                )
            )
        }
    }

    // Profile Operations
    fun createProfile(name: String, colorHex: String) {
        viewModelScope.launch {
            repository.insertProfile(
                ProfileEntity(name = name, avatarColorHex = colorHex, isCurrentUser = false)
            )
        }
    }

    fun selectProfile(profileId: Int) {
        viewModelScope.launch {
            repository.switchProfile(profileId)
            activeProfileId = profileId
            observeProfileData(profileId)
        }
    }

    fun deleteProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
        }
    }

    // Medicine CRUD
    fun saveMedicine(medicine: MedicineEntity) {
        viewModelScope.launch {
            repository.insertMedicine(medicine.copy(profileId = activeProfileId))
        }
    }

    fun updateMedicine(medicine: MedicineEntity) {
        viewModelScope.launch {
            repository.updateMedicine(medicine)
        }
    }

    fun deleteMedicine(medicine: MedicineEntity) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
        }
    }

    // Action Methods for Reminders
    fun confirmDose(medicine: MedicineEntity, status: String = "TAKEN") {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val expected = calculateNextScheduleTime(medicine)

            // Insert dose record
            repository.insertDoseRecord(
                DoseRecordEntity(
                    profileId = activeProfileId,
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    colorHex = medicine.colorHex,
                    status = status,
                    expectedTime = now, // for simplified history marking
                    takenTime = if (status == "TAKEN") now else null,
                    delayMinutes = if (status == "TAKEN") ((now - expected) / (60 * 1000)).toInt().coerceAtLeast(0) else 0
                )
            )

            // Reduce stock
            if (status == "TAKEN" && medicine.currentStock > 0) {
                val newStock = (medicine.currentStock - medicine.quantityPerDose).coerceAtLeast(0f)
                val updatedMed = medicine.copy(currentStock = newStock)
                repository.updateMedicine(updatedMed)

                // Check low stock trigger
                if (newStock <= medicine.stockThreshold) {
                    showLowStockAlert = updatedMed
                }
            }

            // Birth control progression
            if (medicine.category == "Anticoncepcional" && medicine.birthControlMode != "NONE") {
                val maxDays = when (medicine.birthControlMode) {
                    "PACK_21_7" -> 21
                    "PACK_24_4" -> 24
                    "PACK_28" -> 28
                    else -> 21
                }
                val nextDay = if (medicine.currentPackDay >= maxDays) 1 else medicine.currentPackDay + 1
                repository.updateMedicine(medicine.copy(currentPackDay = nextDay))
            }

            // Clear active alarm if this was the alarmed drug
            if (activeAlarmMedicine?.id == medicine.id) {
                stopAlarmSound()
            }
        }
    }

    fun undoDose(medicineId: Int) {
        viewModelScope.launch {
            val records = _doseRecords.value
            val todayStart = getStartOfToday()
            val todayRecord = records.find { record ->
                record.medicineId == medicineId &&
                record.status == "TAKEN" &&
                record.takenTime != null &&
                record.takenTime!! >= todayStart
            }
            if (todayRecord != null) {
                repository.deleteDoseRecord(todayRecord)
                val medicine = _medicines.value.find { it.id == medicineId }
                if (medicine != null) {
                    val newStock = medicine.currentStock + medicine.quantityPerDose
                    var updatedMed = medicine.copy(currentStock = newStock)
                    
                    if (medicine.category == "Anticoncepcional" && medicine.birthControlMode != "NONE") {
                        val maxDays = when (medicine.birthControlMode) {
                            "PACK_21_7" -> 21
                            "PACK_24_4" -> 24
                            "PACK_28" -> 28
                            else -> 21
                        }
                        val prevDay = if (medicine.currentPackDay <= 1) maxDays else medicine.currentPackDay - 1
                        updatedMed = updatedMed.copy(currentPackDay = prevDay)
                    }
                    repository.updateMedicine(updatedMed)
                }
            }
        }
    }

    private fun getStartOfToday(): Long {
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    fun snoozeDose(medicine: MedicineEntity) {
        // Snooze for 10 minutes (simulated here by dismissing alarm, we can schedule it)
        viewModelScope.launch {
            stopAlarmSound()
            // Log snooze
            repository.insertDoseRecord(
                DoseRecordEntity(
                    profileId = activeProfileId,
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    colorHex = medicine.colorHex,
                    status = "SNOOZED",
                    expectedTime = System.currentTimeMillis()
                )
            )
        }
    }

    fun skipDose(medicine: MedicineEntity) {
        viewModelScope.launch {
            stopAlarmSound()
            repository.insertDoseRecord(
                DoseRecordEntity(
                    profileId = activeProfileId,
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    colorHex = medicine.colorHex,
                    status = "SKIPPED",
                    expectedTime = System.currentTimeMillis()
                )
            )
        }
    }

    // Helper to estimate the next due time for a medicine
    fun calculateNextScheduleTime(medicine: MedicineEntity): Long {
        val baseTime = medicine.startDate
        val intervalMs = when (medicine.frequencyType) {
            "QUICK" -> {
                val hours = medicine.frequencyValue.toIntOrNull() ?: 8
                hours * 60 * 60 * 1000L
            }
            "DAILY_TIMES" -> {
                val times = medicine.timesPerDay.coerceAtLeast(1)
                (24 / times) * 60 * 60 * 1000L
            }
            else -> 12 * 60 * 60 * 1000L // default 12h
        }

        val elapsed = System.currentTimeMillis() - baseTime
        if (elapsed < 0) return baseTime

        val intervalsPassed = (elapsed / intervalMs) + 1
        return baseTime + (intervalsPassed * intervalMs)
    }

    // Background loop that triggers alarms and updates countdown
    private fun startAlarmAndCountdownLoop() {
        viewModelScope.launch {
            while (true) {
                val activeMeds = _medicines.value
                if (activeMeds.isNotEmpty()) {
                    var absoluteNextTime = Long.MAX_VALUE
                    var absoluteNextMed: MedicineEntity? = null

                    val now = System.currentTimeMillis()

                    for (med in activeMeds) {
                        val nextDue = calculateNextScheduleTime(med)
                        
                        // Check if we should trigger an alarm
                        // If next due is basically "now" (within 20 seconds) and we aren't already sounding an alarm
                        if (Math.abs(now - nextDue) < 15000L && activeAlarmMedicine == null) {
                            triggerAlarm(med)
                        }

                        if (nextDue < absoluteNextTime) {
                            absoluteNextTime = nextDue
                            absoluteNextMed = med
                        }
                    }

                    if (absoluteNextMed != null) {
                        nextDueMedicineName = absoluteNextMed.name
                        val diff = absoluteNextTime - now
                        if (diff > 0) {
                            val hours = diff / (60 * 60 * 1000)
                            val minutes = (diff % (60 * 60 * 1000)) / (60 * 1000)
                            val seconds = (diff % (60 * 1000)) / 1000
                            countdownText = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                            nextDueTimeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(absoluteNextTime))
                        } else {
                            countdownText = "Agora!"
                            nextDueTimeText = "Vencido"
                        }
                    } else {
                        countdownText = "Sem doses pendentes"
                        nextDueMedicineName = ""
                        nextDueTimeText = ""
                    }
                } else {
                    countdownText = "Nenhum remédio cadastrado"
                    nextDueMedicineName = ""
                    nextDueTimeText = ""
                }
                delay(1000)
            }
        }
    }

    private fun triggerAlarm(medicine: MedicineEntity) {
        activeAlarmMedicine = medicine
        isAlarmSoundPlaying = true
        startToneBeeping()
    }

    private fun startToneBeeping() {
        alarmJob?.cancel()
        alarmJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                while (isAlarmSoundPlaying) {
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 500)
                    delay(1200)
                }
            } catch (e: Exception) {
                Log.e("MedicineViewModel", "ToneGenerator error", e)
            } finally {
                toneGenerator?.release()
                toneGenerator = null
            }
        }
    }

    fun stopAlarmSound() {
        isAlarmSoundPlaying = false
        activeAlarmMedicine = null
        alarmJob?.cancel()
    }

    // Trigger simulated quick test alarm
    fun triggerDemoAlarm(medicine: MedicineEntity) {
        triggerAlarm(medicine)
    }

    // Prescription warnings checking
    private fun checkPrescriptionExpirations(meds: List<MedicineEntity>) {
        val warnings = mutableListOf<String>()
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        for (med in meds) {
            val expiry = med.prescriptionExpiryDate ?: continue
            val diffDays = ((expiry - now) / oneDay).toInt()

            when {
                diffDays < 0 -> warnings.add("Receita de ${med.name} VENCEU!")
                diffDays == 0 -> warnings.add("Receita de ${med.name} vence hoje!")
                diffDays == 1 -> warnings.add("Receita de ${med.name} vence amanhã!")
                diffDays in 2..7 -> warnings.add("Receita de ${med.name} vence em $diffDays dias!")
                diffDays in 8..30 -> warnings.add("Receita de ${med.name} vence em $diffDays dias (menos de um mês).")
            }
        }
        prescriptionWarnings = warnings
    }

    private fun updateRemainingMedicinesCount(meds: List<MedicineEntity>) {
        // Count how many meds still have doses expected today
        medicinesRemainingCount = meds.size // simplify to count active meds
    }

    // Sync cloud simulation (Firestore)
    fun triggerSync() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                delay(1000) // simulated background delay
                Log.d("FirebaseSync", "Sincronização automática em segundo plano concluída com sucesso! ☁️✓")
            } catch (e: Exception) {
                Log.e("FirebaseSync", "Erro na sincronização silenciosa", e)
            }
        }
    }

    // Checks and warns about interactions between drugs
    fun checkDrugInteractions(allMeds: List<MedicineEntity>): List<String> {
        val warnings = mutableListOf<String>()
        val hasAntibiotic = allMeds.any { it.category.equals("Antibiótico", ignoreCase = true) || it.name.contains("Amoxicilina", ignoreCase = true) }
        val hasBirthControl = allMeds.any { it.category.equals("Anticoncepcional", ignoreCase = true) || it.name.contains("Selene", ignoreCase = true) || it.name.contains("Anticoncepcional", ignoreCase = true) }

        if (hasAntibiotic && hasBirthControl) {
            warnings.add("⚠️ Interação Grave: O uso concomitante de Antibióticos (Amoxicilina) e Anticoncepcionais orais reduz a eficácia do contraceptivo. Recomendado uso de método preservativo adicional durante todo o tratamento e por + 7 dias após o término.")
        }

        // Alcohol warning if some meds exist
        val hasParacetamol = allMeds.any { it.name.contains("Paracetamol", ignoreCase = true) || it.name.contains("Tylenol", ignoreCase = true) }
        if (hasParacetamol) {
            warnings.add("⚠️ Alerta de Dieta: Evite consumir álcool enquanto estiver tomando Paracetamol para evitar sobrecarga ou danos ao fígado.")
        }

        val hasAntiInflammatory = allMeds.any { it.name.contains("Ibuprofeno", ignoreCase = true) || it.name.contains("Nimesulida", ignoreCase = true) }
        if (hasAntiInflammatory) {
            warnings.add("⚠️ Alerta Estomacal: Medicamentos anti-inflamatórios devem ser tomados após as refeições para proteger a mucosa gástrica.")
        }

        return warnings
    }

    override fun onCleared() {
        super.onCleared()
        stopAlarmSound()
    }
}
