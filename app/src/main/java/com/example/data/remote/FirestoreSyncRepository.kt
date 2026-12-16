package com.example.data.remote

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.ReminderEntity
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudReminder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberName: String = "",
    val memberRelation: String = "",
    val medicineName: String = "",
    val dosage: String = "",
    val hour: Long = 8L,
    val minute: Long = 0L,
    val frequency: String = "DAILY",
    val daysOfWeek: List<Long> = emptyList(),
    val active: Boolean = true,
    val notes: String? = null,
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudRating(
    @DocumentId val id: String = "",
    val userId: String = "",
    val medicineId: String = "",
    val medicineName: String = "",
    val rating: Long = 5L,
    val note: String? = null,
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
)

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before syncing.")
    }

    fun observeCloudReminders(): Flow<List<CloudReminder>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/reminders"
        emitAll(
            db.collection("users").document(uid).collection("reminders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudReminder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(displayName: String, preferredLanguage: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "KitPham User" }.take(80)
            val safeLang = if (preferredLanguage == "ur") "ur" else "en"
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "preferredLanguage" to safeLang,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "preferredLanguage" to safeLang,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncReminder(reminder: ReminderEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reminders/${reminder.id}"
        return try {
            val uid = requireUserId()
            val safeId = reminder.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("users").document(uid).collection("reminders").document(safeId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            val freq = if (reminder.frequency == "WEEKLY") "WEEKLY" else "DAILY"
            val days = reminder.daysOfWeek.take(7)
            val noteClean = reminder.notes.trim().take(200)

            if (existingSnap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "memberName" to reminder.memberName.trim().ifBlank { "Self" }.take(60),
                    "memberRelation" to reminder.memberRelation.trim().ifBlank { "Self" }.take(40),
                    "medicineName" to reminder.medicineName.trim().ifBlank { "Medicine" }.take(100),
                    "dosage" to reminder.dosage.trim().ifBlank { "1 dose" }.take(60),
                    "hour" to reminder.hour.coerceIn(0, 23),
                    "minute" to reminder.minute.coerceIn(0, 59),
                    "frequency" to freq,
                    "daysOfWeek" to days,
                    "active" to reminder.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (noteClean.isNotEmpty()) {
                    updates["notes"] = noteClean
                }
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "memberName" to reminder.memberName.trim().ifBlank { "Self" }.take(60),
                    "memberRelation" to reminder.memberRelation.trim().ifBlank { "Self" }.take(40),
                    "medicineName" to reminder.medicineName.trim().ifBlank { "Medicine" }.take(100),
                    "dosage" to reminder.dosage.trim().ifBlank { "1 dose" }.take(60),
                    "hour" to reminder.hour.coerceIn(0, 23),
                    "minute" to reminder.minute.coerceIn(0, 59),
                    "frequency" to freq,
                    "daysOfWeek" to days,
                    "active" to reminder.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (noteClean.isNotEmpty()) {
                    payload["notes"] = noteClean
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudReminder(reminderId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reminders/$reminderId"
        return try {
            val uid = requireUserId()
            val safeId = reminderId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("users").document(uid).collection("reminders").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncRating(medicineId: String, medicineName: String, rating: Int, note: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ratings/$medicineId"
        return try {
            val uid = requireUserId()
            val safeId = medicineId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
            val docRef = db.collection("users").document(uid).collection("ratings").document(safeId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            val cleanRating = rating.coerceIn(1, 5)
            val cleanName = medicineName.trim().ifBlank { "Medicine" }.take(120)
            val cleanNote = note.trim().take(300)

            if (existingSnap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "medicineName" to cleanName,
                    "rating" to cleanRating,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanNote.isNotEmpty()) {
                    updates["note"] = cleanNote
                }
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "medicineId" to safeId,
                    "medicineName" to cleanName,
                    "rating" to cleanRating,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanNote.isNotEmpty()) {
                    payload["note"] = cleanNote
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
