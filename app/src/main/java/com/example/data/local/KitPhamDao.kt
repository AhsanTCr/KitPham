package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KitPhamDao {
    @Query("SELECT * FROM medicines ORDER BY searchCount DESC, genericName ASC")
    fun observeAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun getMedicineCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<MedicineEntity>)

    @Query("UPDATE medicines SET searchCount = searchCount + 1 WHERE id = :medicineId")
    suspend fun incrementSearchCount(medicineId: String)

    @Query("UPDATE medicines SET rating = :newRating, ratingCount = :newCount WHERE id = :medicineId")
    suspend fun updateMedicineRating(medicineId: String, newRating: Double, newCount: Int)

    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET active = :active WHERE id = :id")
    suspend fun setReminderActive(id: String, active: Boolean)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: String)

    @Query("SELECT * FROM user_ratings")
    fun observeUserRatings(): Flow<List<UserRatingEntity>>

    @Query("SELECT * FROM user_ratings WHERE medicineId = :medicineId LIMIT 1")
    suspend fun getUserRating(medicineId: String): UserRatingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserRating(userRating: UserRatingEntity)
}
