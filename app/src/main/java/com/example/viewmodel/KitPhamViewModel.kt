package com.example.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.KitPhamDao
import com.example.data.local.KitPhamDatabase
import com.example.data.local.MedicineEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ReminderEntity
import com.example.data.local.UserRatingEntity
import com.example.data.remote.AiAnalysisState
import com.example.data.remote.ClinicalAiRepository
import com.example.data.remote.FirestoreSyncRepository
import com.example.notifications.ReminderScheduler
import com.example.updater.AppUpdateManager
import com.example.updater.GitHubReleaseChecker
import com.example.updater.UpdateUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.min
import kotlin.math.roundToInt

enum class SafetyStatus {
    SAFE, MODERATE, UNSAFE
}

data class InteractionCheckResult(
    val medA: MedicineEntity?,
    val medB: MedicineEntity?,
    val status: SafetyStatus,
    val summary: String,
    val details: List<String>
)

data class DoseCalculationResult(
    val medicine: MedicineEntity,
    val ageYears: Double,
    val weightKg: Double,
    val singleDoseMg: Double,
    val maxDailyMg: Double,
    val guidance: String,
    val pediatricAlert: String? = null
)

data class PrescriptionRow(
    val inputName: String,
    val matchedMedicine: MedicineEntity?,
    val conditionsTreated: String,
    val category: String,
    val rxRequired: Boolean,
    val warningCount: Int
)

data class PrescriptionAnalysisResult(
    val rows: List<PrescriptionRow>,
    val detectedInteractions: List<String>
)

data class KitPhamStats(
    val totalMedicines: Int = 0,
    val rxCount: Int = 0,
    val otcCount: Int = 0,
    val categoryCounts: List<Pair<String, Int>> = emptyList(),
    val mostSearched: List<MedicineEntity> = emptyList(),
    val highestWarningMedicines: List<MedicineEntity> = emptyList()
)

class KitPhamViewModel(
    private val appContext: Context,
    private val dao: KitPhamDao,
    private val prefs: PreferencesManager,
    private val clinicalAi: ClinicalAiRepository,
    private val firestoreSync: FirestoreSyncRepository,
    private val updateManager: AppUpdateManager
) : ViewModel() {

    val updateState: StateFlow<UpdateUiState> = updateManager.state

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isOnline = MutableStateFlow(checkNetworkOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    val medicines: StateFlow<List<MedicineEntity>> = dao.observeAllMedicines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = dao.observeAllReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val userRatings: StateFlow<Map<String, UserRatingEntity>> = dao.observeUserRatings()
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.medicineId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val isUrdu: StateFlow<Boolean> = prefs.languageFlow
        .combine(MutableStateFlow(Unit)) { code, _ -> code == "ur" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val hasSeenIntro: StateFlow<Boolean?> = prefs.hasSeenIntroFlow
        .combine(MutableStateFlow(Unit)) { seen, _ -> seen }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val stats: StateFlow<KitPhamStats> = medicines
        .combine(MutableStateFlow(Unit)) { list, _ ->
            if (list.isEmpty()) KitPhamStats()
            else {
                val rx = list.count { it.prescriptionRequired }
                val otc = list.size - rx
                val cats = list.groupingBy { it.category }.eachCount()
                    .entries.sortedByDescending { it.value }
                    .map { it.key to it.value }
                val topSearched = list.sortedByDescending { it.searchCount }.take(8)
                val highWarning = list.sortedByDescending { it.warningCount }.take(8)
                KitPhamStats(
                    totalMedicines = list.size,
                    rxCount = rx,
                    otcCount = otc,
                    categoryCounts = cats,
                    mostSearched = topSearched,
                    highestWarningMedicines = highWarning
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), KitPhamStats())

    private val _selectedMedicine = MutableStateFlow<MedicineEntity?>(null)
    val selectedMedicine: StateFlow<MedicineEntity?> = _selectedMedicine.asStateFlow()

    private val _aiState = MutableStateFlow<AiAnalysisState>(AiAnalysisState.Idle)
    val aiState: StateFlow<AiAnalysisState> = _aiState.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            KitPhamDatabase.ensureSeeded(appContext)
        }
        updateManager.checkOnLaunch(viewModelScope)
    }

    private fun checkNetworkOnline(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _isOnline.value = checkNetworkOnline()
            KitPhamDatabase.ensureSeeded(appContext)
            updateManager.checkOnLaunch(viewModelScope)
            delay(500L)
            _isRefreshing.value = false
        }
    }

    fun checkUpdatesManually() {
        _isOnline.value = checkNetworkOnline()
        updateManager.checkManually(viewModelScope)
    }

    fun openUpdateDialog() = updateManager.openUpdateDialog()
    fun dismissOptionalUpdateDialog() = updateManager.dismissOptionalDialog(viewModelScope)
    fun dismissUpdateBanner() = updateManager.dismissHomeBanner(viewModelScope)
    fun clearUpdateNotice() = updateManager.clearManualNotice()
    fun openExternalUpdateBrowser(context: Context, releaseUrl: String? = null) =
        updateManager.openExternalUpdateBrowser(context, releaseUrl)

    fun toggleLanguage() {
        viewModelScope.launch {
            prefs.setLanguage(if (isUrdu.value) "en" else "ur")
        }
    }

    fun markIntroSeen() {
        viewModelScope.launch {
            prefs.setHasSeenIntro(true)
        }
    }

    fun openMedicineDetail(medicine: MedicineEntity, countSearch: Boolean = true) {
        _selectedMedicine.value = medicine
        if (countSearch) {
            viewModelScope.launch {
                dao.incrementSearchCount(medicine.id)
            }
        }
    }

    fun closeMedicineDetail() {
        _selectedMedicine.value = null
    }

    fun rateMedicine(medicine: MedicineEntity, stars: Int, note: String) {
        val clamped = stars.coerceIn(1, 5)
        viewModelScope.launch {
            val prev = dao.getUserRating(medicine.id)
            dao.upsertUserRating(
                UserRatingEntity(
                    medicineId = medicine.id,
                    rating = clamped,
                    note = note.trim()
                )
            )
            val currentTotal = medicine.rating * medicine.ratingCount
            val updatedCount = if (prev == null) medicine.ratingCount + 1 else medicine.ratingCount
            val updatedTotal = if (prev == null) {
                currentTotal + clamped
            } else {
                currentTotal - prev.rating + clamped
            }
            val newAvg = ((updatedTotal / updatedCount.coerceAtLeast(1)) * 10.0).roundToInt() / 10.0
            dao.updateMedicineRating(medicine.id, newAvg, updatedCount)
            _selectedMedicine.value = medicine.copy(rating = newAvg, ratingCount = updatedCount)

            if (Firebase.auth.currentUser != null) {
                firestoreSync.syncRating(medicine.id, medicine.genericName, clamped, note)
            }
        }
    }

    fun findMedicineByName(query: String): MedicineEntity? {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isBlank()) return null
        val list = medicines.value
        return list.firstOrNull {
            it.genericName.lowercase(Locale.ROOT) == q ||
                it.brandNames.lowercase(Locale.ROOT).split(",").any { b -> b.trim() == q }
        } ?: list.firstOrNull {
            it.genericName.lowercase(Locale.ROOT).contains(q) ||
                it.brandNames.lowercase(Locale.ROOT).contains(q)
        }
    }

    fun checkInteraction(queryA: String, queryB: String): InteractionCheckResult {
        val medA = findMedicineByName(queryA)
        val medB = findMedicineByName(queryB)
        if (medA == null || medB == null) {
            return InteractionCheckResult(
                medA = medA,
                medB = medB,
                status = SafetyStatus.MODERATE,
                summary = "One or both medicines were not matched in the local catalog. Try Deep AI Clinical Thinking below.",
                details = emptyList()
            )
        }
        if (medA.id == medB.id) {
            return InteractionCheckResult(
                medA = medA,
                medB = medB,
                status = SafetyStatus.UNSAFE,
                summary = "Duplicate Therapy: ${medA.genericName} selected twice.",
                details = listOf("Taking the same generic medicine under two brand names causes overdose risk.")
            )
        }

        val interA = KitPhamDatabase.parseInteractions(medA.interactionsJson)
        val interB = KitPhamDatabase.parseInteractions(medB.interactionsJson)
        val findings = mutableListOf<Pair<String, String>>()

        interA.forEach { item ->
            if (medB.genericName.contains(item.target, ignoreCase = true) ||
                item.target.contains(medB.genericName, ignoreCase = true) ||
                medB.brandNames.contains(item.target, ignoreCase = true)
            ) {
                findings.add(item.severity to "${medA.genericName} + ${medB.genericName}: ${item.detail}")
            }
        }
        interB.forEach { item ->
            if (medA.genericName.contains(item.target, ignoreCase = true) ||
                item.target.contains(medA.genericName, ignoreCase = true) ||
                medA.brandNames.contains(item.target, ignoreCase = true)
            ) {
                findings.add(item.severity to "${medB.genericName} + ${medA.genericName}: ${item.detail}")
            }
        }

        // Duplicate therapeutic class check (e.g., two NSAIDs or two PPIs)
        if (medA.category == "NSAID" && medB.category == "NSAID") {
            findings.add("HIGH" to "Dual NSAID combination (${medA.genericName} + ${medB.genericName}) markedly raises stomach ulcer, bleeding, and kidney injury risk.")
        }
        if (medA.category == "Antacid" && medB.category == "Antacid" &&
            medA.genericName.endsWith("prazole") && medB.genericName.endsWith("prazole")
        ) {
            findings.add("MODERATE" to "Duplicate PPI therapy (${medA.genericName} + ${medB.genericName}) offers no extra benefit.")
        }

        val distinctDetails = findings.map { it.second }.distinct()
        val hasHigh = findings.any { it.first.equals("HIGH", ignoreCase = true) }
        val hasMod = findings.any { it.first.equals("MODERATE", ignoreCase = true) }

        return when {
            hasHigh -> InteractionCheckResult(
                medA = medA,
                medB = medB,
                status = SafetyStatus.UNSAFE,
                summary = "High-Risk Interaction Detected between ${medA.genericName} and ${medB.genericName}.",
                details = distinctDetails
            )
            hasMod || distinctDetails.isNotEmpty() -> InteractionCheckResult(
                medA = medA,
                medB = medB,
                status = SafetyStatus.MODERATE,
                summary = "Moderate Interaction — Monitor closely or adjust timing.",
                details = distinctDetails
            )
            else -> InteractionCheckResult(
                medA = medA,
                medB = medB,
                status = SafetyStatus.SAFE,
                summary = "No major interaction documented between ${medA.genericName} and ${medB.genericName}.",
                details = listOf("Standard precautions still apply. Confirm allergies and kidney/liver status with your pharmacist.")
            )
        }
    }

    fun calculateDose(medicine: MedicineEntity, ageYears: Double, weightKg: Double): DoseCalculationResult {
        val isPediatric = ageYears < 12.0 || weightKg < 40.0
        val genericLower = medicine.genericName.lowercase(Locale.ROOT)
        val alert = buildString {
            if (ageYears < 16.0 && genericLower.contains("aspirin")) {
                append("WARNING: Aspirin is contraindicated under 16 years due to Reye's syndrome risk. ")
            }
            if (ageYears < 8.0 && genericLower.contains("doxycycline")) {
                append("WARNING: Doxycycline is avoided under 8 years due to permanent tooth staining. ")
            }
            if (ageYears < 2.0 && genericLower.contains("loperamide")) {
                append("WARNING: Loperamide is contraindicated under 2 years. Use ORS + Zincat. ")
            }
            if (ageYears < 18.0 && (genericLower.contains("ciprofloxacin") || genericLower.contains("levofloxacin") || genericLower.contains("moxifloxacin"))) {
                append("CAUTION: Fluoroquinolones are generally avoided under 18 years unless specialist-directed. ")
            }
        }.ifBlank { null }

        val calculatedSingleMg = if (medicine.mgPerKg > 0.0 && isPediatric) {
            min(medicine.mgPerKg * weightKg, medicine.adultDoseMg.takeIf { it > 0.0 } ?: Double.MAX_VALUE)
        } else if (medicine.adultDoseMg > 0.0) {
            medicine.adultDoseMg
        } else {
            0.0
        }

        val unitText = if (calculatedSingleMg > 0.0) {
            val formatted = if (calculatedSingleMg < 5.0) {
                String.format(Locale.US, "%.2f mg", calculatedSingleMg)
            } else {
                "${calculatedSingleMg.roundToInt()} mg"
            }
            val maxStr = if (medicine.maxDailyMg > 0.0) {
                " | Max Daily Cap: ${medicine.maxDailyMg.roundToInt()} mg/day"
            } else ""
            "Calculated Single Dose: $formatted (${if (isPediatric) "Pediatric ${medicine.mgPerKg} mg/kg" else "Standard Adult"})$maxStr"
        } else {
            "Topical / Drop / Inhaler formulation — follow fixed product unit instructions."
        }

        return DoseCalculationResult(
            medicine = medicine,
            ageYears = ageYears,
            weightKg = weightKg,
            singleDoseMg = calculatedSingleMg,
            maxDailyMg = medicine.maxDailyMg,
            guidance = "$unitText\n\nOfficial Reference: ${medicine.recommendedDose}",
            pediatricAlert = alert
        )
    }

    fun analyzePrescription(queries: List<String>, urdu: Boolean): PrescriptionAnalysisResult {
        val clean = queries.map { it.trim() }.filter { it.isNotEmpty() }
        val rows = clean.map { q ->
            val med = findMedicineByName(q)
            PrescriptionRow(
                inputName = q,
                matchedMedicine = med,
                conditionsTreated = if (med != null) {
                    if (urdu) med.usedForUr else med.usedFor
                } else {
                    if (urdu) "مقامی ڈیٹا بیس میں نہیں ملا — نیچے اے آئی تجزیہ استعمال کریں"
                    else "Not matched locally — tap Deep AI Clinical Thinking below"
                },
                category = med?.category ?: "Unknown",
                rxRequired = med?.prescriptionRequired ?: false,
                warningCount = med?.warningCount ?: 0
            )
        }

        val pairInteractions = mutableListOf<String>()
        val matched = rows.mapNotNull { it.matchedMedicine }
        for (i in matched.indices) {
            for (j in i + 1 until matched.size) {
                val res = checkInteraction(matched[i].genericName, matched[j].genericName)
                if (res.status != SafetyStatus.SAFE) {
                    pairInteractions.addAll(res.details)
                }
            }
        }
        return PrescriptionAnalysisResult(
            rows = rows,
            detectedInteractions = pairInteractions.distinct()
        )
    }

    fun askDeepClinicalAi(prompt: String) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            clinicalAi.streamDeepClinicalAnalysis(prompt).collect { state ->
                _aiState.value = state
            }
        }
    }

    fun resetAiState() {
        aiJob?.cancel()
        _aiState.value = AiAnalysisState.Idle
    }

    fun saveReminder(
        memberName: String,
        memberRelation: String,
        medicineName: String,
        dosage: String,
        hour: Int,
        minute: Int,
        frequency: String,
        daysOfWeek: List<Int>,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = ReminderEntity(
                id = "rem_${UUID.randomUUID().toString().take(12)}",
                memberName = memberName.trim().ifBlank { "Self" },
                memberRelation = memberRelation.trim().ifBlank { "Self" },
                medicineName = medicineName.trim(),
                dosage = dosage.trim().ifBlank { "1 dose" },
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                frequency = if (frequency == "WEEKLY") "WEEKLY" else "DAILY",
                daysOfWeekCsv = daysOfWeek.ifEmpty { listOf(1, 2, 3, 4, 5, 6, 7) }.joinToString(","),
                active = true,
                notes = notes.trim()
            )
            dao.upsertReminder(entity)
            ReminderScheduler.scheduleReminder(appContext, entity)
            if (Firebase.auth.currentUser != null) {
                firestoreSync.syncReminder(entity)
            }
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val next = reminder.copy(active = !reminder.active)
            dao.upsertReminder(next)
            ReminderScheduler.scheduleReminder(appContext, next)
            if (Firebase.auth.currentUser != null) {
                firestoreSync.syncReminder(next)
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            dao.deleteReminderById(reminder.id)
            ReminderScheduler.cancelReminder(appContext, reminder.id)
            if (Firebase.auth.currentUser != null) {
                firestoreSync.deleteCloudReminder(reminder.id)
            }
        }
    }

    fun syncAccountNow(displayName: String) {
        viewModelScope.launch {
            if (Firebase.auth.currentUser == null) return@launch
            _syncMessage.value = "Syncing with cloud..."
            val lang = if (isUrdu.value) "ur" else "en"
            firestoreSync.upsertUserProfile(displayName, lang)
            dao.getAllRemindersOnce().forEach { reminder ->
                firestoreSync.syncReminder(reminder)
            }
            _syncMessage.value = "Backed up reminders & preferences to your Google account."
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = context.applicationContext
                val db = KitPhamDatabase.getInstance(app)
                val prefs = PreferencesManager(app)
                KitPhamViewModel(
                    appContext = app,
                    dao = db.kitPhamDao(),
                    prefs = prefs,
                    clinicalAi = ClinicalAiRepository(),
                    firestoreSync = FirestoreSyncRepository(app),
                    updateManager = AppUpdateManager(prefs, GitHubReleaseChecker(prefs))
                )
            }
        }
    }
}
