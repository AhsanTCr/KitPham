package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

@Database(
    entities = [MedicineEntity::class, ReminderEntity::class, UserRatingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KitPhamDatabase : RoomDatabase() {
    abstract fun kitPhamDao(): KitPhamDao

    companion object {
        @Volatile
        private var INSTANCE: KitPhamDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): KitPhamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KitPhamDatabase::class.java,
                    "kitpham_offline_db"
                ).build().also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(context: Context) = withContext(Dispatchers.IO) {
            val db = getInstance(context)
            val dao = db.kitPhamDao()
            if (dao.getMedicineCount() > 0) return@withContext
            seedMutex.withLock {
                if (dao.getMedicineCount() > 0) return@withLock
                val jsonText = context.assets.open("pakistani_medicines.json")
                    .bufferedReader()
                    .use { it.readText() }
                val jsonArray = JSONArray(jsonText)
                val list = ArrayList<MedicineEntity>(jsonArray.length())
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val zonesArr = obj.optJSONArray("bodyZones")
                    val zones = if (zonesArr != null) {
                        (0 until zonesArr.length()).joinToString(",") { idx -> zonesArr.optString(idx) }
                    } else ""
                    val interactionsArr = obj.optJSONArray("interactions") ?: JSONArray()
                    list.add(
                        MedicineEntity(
                            id = obj.getString("id"),
                            genericName = obj.getString("genericName"),
                            brandNames = obj.getString("brandNames"),
                            manufacturer = obj.optString("manufacturer", "Pakistan Pharma"),
                            category = obj.getString("category"),
                            usedFor = obj.getString("usedFor"),
                            usedForUr = obj.optString("usedForUr", obj.getString("usedFor")),
                            bodyZonesCsv = zones,
                            recommendedDose = obj.getString("recommendedDose"),
                            mgPerKg = obj.optDouble("mgPerKg", 0.0),
                            adultDoseMg = obj.optDouble("adultDoseMg", 0.0),
                            maxDailyMg = obj.optDouble("maxDailyMg", 0.0),
                            sideEffects = obj.getString("sideEffects"),
                            warnings = obj.getString("warnings"),
                            prescriptionRequired = obj.optBoolean("prescriptionRequired", false),
                            storage = obj.getString("storage"),
                            interactionsJson = interactionsArr.toString(),
                            rating = obj.optDouble("rating", 4.5),
                            ratingCount = obj.optInt("ratingCount", 100),
                            searchCount = obj.optInt("searchCount", 100)
                        )
                    )
                }
                dao.insertMedicines(list)
            }
        }

        fun parseInteractions(jsonString: String): List<DrugInteractionInfo> {
            return try {
                val arr = JSONArray(jsonString)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    DrugInteractionInfo(
                        target = o.optString("target", ""),
                        severity = o.optString("severity", "MODERATE"),
                        detail = o.optString("detail", "")
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
