package com.redaddphone.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyStatsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun ensureRow(row: DailyStats)

    @Query("UPDATE daily_stats SET steps = :steps WHERE date = :date")
    suspend fun setSteps(date: String, steps: Int)

    @Query("UPDATE daily_stats SET screenTimeMs = :ms, unlockCount = :unlocks WHERE date = :date")
    suspend fun setScreen(date: String, ms: Long, unlocks: Int)

    @Query("UPDATE daily_stats SET ecoPoints = :points WHERE date = :date")
    suspend fun setEcoPoints(date: String, points: Int)

    @Query("UPDATE daily_stats SET focusMinutes = focusMinutes + :minutes WHERE date = :date")
    suspend fun addFocusMinutes(date: String, minutes: Int)

    @Query("UPDATE daily_stats SET cyclingKm = cyclingKm + :km WHERE date = :date")
    suspend fun addCyclingKm(date: String, km: Float)

    @Query("SELECT * FROM daily_stats WHERE date = :date")
    fun observe(date: String): Flow<DailyStats?>

    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<DailyStats>>
}

@Dao
interface AppLimitDao {
    @Query("SELECT * FROM app_limits ORDER BY label COLLATE NOCASE")
    fun observeAll(): Flow<List<AppLimit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(limit: AppLimit)

    @Delete
    suspend fun delete(limit: AppLimit)
}

@Dao
interface EcoLogDao {
    @Query("SELECT * FROM eco_log WHERE date = :date")
    fun observeForDate(date: String): Flow<List<EcoLog>>

    @Query("SELECT COALESCE(SUM(points), 0) FROM eco_log WHERE date = :date")
    suspend fun sumForDate(date: String): Int

    @Query("SELECT COALESCE(SUM(points), 0) FROM eco_log")
    fun observeLifetimePoints(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: EcoLog)

    @Query("DELETE FROM eco_log WHERE date = :date AND challengeId = :id")
    suspend fun remove(date: String, id: String)
}

@Dao
interface FocusSessionDao {
    @Insert
    suspend fun insert(session: FocusSession)

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<FocusSession>>
}
