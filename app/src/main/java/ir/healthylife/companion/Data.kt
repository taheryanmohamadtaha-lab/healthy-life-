package ir.healthylife.companion

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// ---------- Room ----------

@Entity(tableName = "daily_log")
data class DailyLog(
    @PrimaryKey val date: String,
    val backPain: Int = 0,
    val legPain: Int = 0,
    val mobility: Int = 3,
    val energy: Int = 3,
    val sleep: Int = 3,
    val water: Int = 0,
    val numbness: Boolean = false,
    val weakness: Boolean = false,
    val worseAfterActivity: Boolean = false,
    /** bladder/bowel change, saddle numbness or rapidly progressive leg weakness */
    val redFlag: Boolean = false,
    val checkedIn: Boolean = false,
)

@Entity(tableName = "weights")
data class WeightEntry(@PrimaryKey val date: String, val kg: Float)

@Entity(tableName = "foods")
data class FoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val meal: String,
    val name: String,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
)

@Entity(tableName = "done", primaryKeys = ["date", "exerciseId"])
data class ExerciseDone(val date: String, val exerciseId: String, val minutes: Int)

@Dao
interface AppDao {
    @Query("SELECT * FROM daily_log WHERE date = :d")
    fun log(d: String): Flow<DailyLog?>

    @Query("SELECT * FROM daily_log ORDER BY date DESC LIMIT 30")
    fun recentLogs(): Flow<List<DailyLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(l: DailyLog)

    @Query("SELECT * FROM weights ORDER BY date")
    fun weights(): Flow<List<WeightEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeight(w: WeightEntry)

    @Query("SELECT * FROM foods WHERE date = :d ORDER BY id")
    fun foods(d: String): Flow<List<FoodEntry>>

    @Query("SELECT * FROM foods WHERE date >= :from")
    fun foodsSince(from: String): Flow<List<FoodEntry>>

    @Insert
    suspend fun addFood(f: FoodEntry)

    @Delete
    suspend fun deleteFood(f: FoodEntry)

    @Query("SELECT * FROM done WHERE date >= :from")
    fun doneSince(from: String): Flow<List<ExerciseDone>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addDone(e: ExerciseDone)

    @Query("DELETE FROM done WHERE date = :d AND exerciseId = :id")
    suspend fun removeDone(d: String, id: String)
}

@Database(
    entities = [DailyLog::class, WeightEntry::class, FoodEntry::class, ExerciseDone::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile private var instance: AppDb? = null
        fun get(c: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(c.applicationContext, AppDb::class.java, "hlc.db")
                .build().also { instance = it }
        }
    }
}

// ---------- DataStore (profile & settings) ----------

val DEFAULT_TIMES = listOf(420, 450, 480, 780, 990, 1230, 1290, 1380)

data class Profile(
    val name: String = "",
    val age: Int = 41,
    val male: Boolean = true,
    val heightCm: Int = 175,
    val weightKg: Float = 115f,
    val targetKg: Float = 95f,
    val walkMinutes: Int = 10,
    val breakEveryMin: Int = 45,
    val foodNotes: String = "",
    val remindersEnabled: Boolean = true,
    /** 0 = system, 1 = light, 2 = dark */
    val themeMode: Int = 0,
    /** user confirms a physiotherapist approved the locked exercises */
    val physioApproved: Boolean = false,
    val times: List<Int> = DEFAULT_TIMES,
)

private val Context.ds by preferencesDataStore("profile")

class ProfileRepo(private val c: Context) {
    private object K {
        val name = stringPreferencesKey("name")
        val age = intPreferencesKey("age")
        val male = booleanPreferencesKey("male")
        val h = intPreferencesKey("h")
        val w = floatPreferencesKey("w")
        val t = floatPreferencesKey("t")
        val walk = intPreferencesKey("walk")
        val brk = intPreferencesKey("brk")
        val notes = stringPreferencesKey("notes")
        val rem = booleanPreferencesKey("rem")
        val theme = intPreferencesKey("theme")
        val physio = booleanPreferencesKey("physio")
        val times = stringPreferencesKey("times")
    }

    val profile: Flow<Profile> = c.ds.data.map { p ->
        val d = Profile()
        Profile(
            name = p[K.name] ?: d.name,
            age = p[K.age] ?: d.age,
            male = p[K.male] ?: d.male,
            heightCm = p[K.h] ?: d.heightCm,
            weightKg = p[K.w] ?: d.weightKg,
            targetKg = p[K.t] ?: d.targetKg,
            walkMinutes = p[K.walk] ?: d.walkMinutes,
            breakEveryMin = p[K.brk] ?: d.breakEveryMin,
            foodNotes = p[K.notes] ?: d.foodNotes,
            remindersEnabled = p[K.rem] ?: d.remindersEnabled,
            themeMode = p[K.theme] ?: d.themeMode,
            physioApproved = p[K.physio] ?: d.physioApproved,
            times = p[K.times]?.split(",")?.mapNotNull { it.toIntOrNull() }
                ?.takeIf { it.size == DEFAULT_TIMES.size } ?: d.times,
        )
    }

    suspend fun update(f: (Profile) -> Profile) {
        val n = f(profile.first())
        c.ds.edit {
            it[K.name] = n.name
            it[K.age] = n.age
            it[K.male] = n.male
            it[K.h] = n.heightCm
            it[K.w] = n.weightKg
            it[K.t] = n.targetKg
            it[K.walk] = n.walkMinutes
            it[K.brk] = n.breakEveryMin
            it[K.notes] = n.foodNotes
            it[K.rem] = n.remindersEnabled
            it[K.theme] = n.themeMode
            it[K.physio] = n.physioApproved
            it[K.times] = n.times.joinToString(",")
        }
    }
}
