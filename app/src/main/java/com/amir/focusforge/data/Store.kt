package com.amir.focusforge.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import com.amir.focusforge.util.sample
import java.time.LocalDate

@Entity
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val category: String = "Health",
    val color: Int = 0,
    val goal: String = "",
    val reminder: String = "",
    val days: Int = 127,
    val sample: Boolean = false,
    val start: Long = LocalDate.now().toEpochDay()
)

@Entity(primaryKeys = ["habit", "day"])
data class CheckIn(val habit: Long, val day: Long)

@Entity
data class Session(
    val day: Long, val minutes: Int, val habit: Long?,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Entity
data class Preferences(
    @PrimaryKey val id: Int = 1,
    val focus: Int = 25, val shortBreak: Int = 5, val longBreak: Int = 15
) {
    fun durations() = listOf(focus, shortBreak, longBreak)
}

data class Dashboard(
    val habits: List<Habit> = emptyList(),
    val checks: Set<CheckIn> = emptySet(),
    val sessions: List<Session> = emptyList(),
    val preferences: Preferences = Preferences()
)

@Dao
interface TrackerDao {
    @Query("SELECT * FROM Habit ORDER BY id") fun habits(): Flow<List<Habit>>
    @Query("SELECT * FROM CheckIn") fun checks(): Flow<List<CheckIn>>
    @Query("SELECT * FROM Session") fun sessions(): Flow<List<Session>>
    @Query("SELECT * FROM Preferences LIMIT 1") fun settings(): Flow<Preferences?>
    @Query("SELECT COUNT(*) FROM Habit WHERE sample=1") suspend fun sampleCount(): Int
    @Insert suspend fun insert(habit: Habit): Long
    @Update suspend fun update(habit: Habit)
    @Upsert suspend fun save(settings: Preferences)
    @Insert suspend fun log(session: Session)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun check(item: CheckIn): Long
    @Delete suspend fun uncheck(item: CheckIn)
    @Query("DELETE FROM Habit WHERE id=:id") suspend fun delete(id: Long)
    @Query("DELETE FROM CheckIn WHERE habit=:id") suspend fun forget(id: Long)
    @Query("UPDATE Session SET habit=NULL WHERE habit=:id") suspend fun unlink(id: Long)
    @Query("DELETE FROM Habit") suspend fun clearHabits()
    @Query("DELETE FROM CheckIn") suspend fun clearChecks()
    @Query("DELETE FROM Session") suspend fun clearSessions()
    @Query("DELETE FROM Preferences") suspend fun clearSettings()
}

@Database(entities = [Habit::class, CheckIn::class, Session::class, Preferences::class],
    version = 1, exportSchema = false)
abstract class ForgeDatabase : RoomDatabase() {
    abstract fun tracker(): TrackerDao
    companion object {
        @Volatile private var instance: ForgeDatabase? = null
        fun get(context: Context) = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext,
                ForgeDatabase::class.java, "forge.db").build().also { instance = it }
        }
    }
}

class Repository(private val db: ForgeDatabase) {
    private val dao = db.tracker()
    val dashboard = combine(dao.habits(), dao.checks(), dao.sessions(), dao.settings()) { h, c, s, p ->
        Dashboard(h, c.toSet(), s, p ?: Preferences())
    }
    suspend fun save(h: Habit) {
        if (h.id == 0L) dao.insert(h) else dao.update(h)
    }
    suspend fun save(p: Preferences) = dao.save(p)
    suspend fun log(s: Session) = dao.log(s)
    suspend fun toggle(c: CheckIn) = db.withTransaction {
        if (dao.check(c) == -1L) dao.uncheck(c)
    }
    suspend fun delete(id: Long) = db.withTransaction {
        dao.forget(id)
        dao.unlink(id)
        dao.delete(id)
    }
    suspend fun clear() = db.withTransaction {
        dao.clearChecks()
        dao.clearSessions()
        dao.clearHabits()
        dao.clearSettings()
    }
    suspend fun seed(today: Long) = db.withTransaction { if (dao.sampleCount() == 0) sample(dao, today) }
}
