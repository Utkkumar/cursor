package com.dicelock.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dicelock.data.local.db.AchievementEntity
import com.dicelock.data.local.db.AppSkipStatsEntity
import com.dicelock.data.local.db.ControlledAppEntity
import com.dicelock.data.local.db.DailyUsageEntity
import com.dicelock.data.local.db.LifetimeStatsEntity
import com.dicelock.data.local.db.UnlockHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ControlledAppDao {
    @Query("SELECT * FROM controlled_apps ORDER BY diceGroupIndex, diceNumber")
    fun observeAll(): Flow<List<ControlledAppEntity>>

    @Query("SELECT * FROM controlled_apps WHERE isEnabled = 1 ORDER BY diceGroupIndex, diceNumber")
    fun observeEnabled(): Flow<List<ControlledAppEntity>>

    @Query("SELECT * FROM controlled_apps WHERE packageName = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): ControlledAppEntity?

    @Query("SELECT * FROM controlled_apps WHERE diceGroupIndex = :groupIndex AND isEnabled = 1")
    suspend fun getByDiceGroup(groupIndex: Int): List<ControlledAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<ControlledAppEntity>)

    @Update
    suspend fun update(app: ControlledAppEntity)

    @Query("DELETE FROM controlled_apps WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("UPDATE controlled_apps SET remainingMinutes = dailyAllocationMinutes, usedMinutesToday = 0")
    suspend fun resetDailyLimits()
}

@Dao
interface UnlockHistoryDao {
    @Insert
    suspend fun insert(entry: UnlockHistoryEntity): Long

    @Query("SELECT * FROM unlock_history ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<UnlockHistoryEntity>>

    @Query("SELECT * FROM unlock_history WHERE timestamp >= :startMillis ORDER BY timestamp ASC")
    suspend fun getSince(startMillis: Long): List<UnlockHistoryEntity>

    @Query("SELECT COUNT(*) FROM unlock_history WHERE timestamp >= :startMillis")
    suspend fun countSince(startMillis: Long): Int
}

@Dao
interface DailyUsageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyUsageEntity)

    @Query("SELECT * FROM daily_usage WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): DailyUsageEntity?

    @Query("SELECT * FROM daily_usage WHERE date >= :startDate ORDER BY date ASC")
    suspend fun getSinceDate(startDate: String): List<DailyUsageEntity>

    @Query("SELECT * FROM daily_usage ORDER BY date DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<DailyUsageEntity>>
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY unlockedAt IS NULL, title ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AchievementEntity>)

    @Query("UPDATE achievements SET unlockedAt = :timestamp WHERE id = :id AND unlockedAt IS NULL")
    suspend fun unlock(id: String, timestamp: Long): Int
}

@Dao
interface LifetimeStatsDao {
    @Query("SELECT * FROM lifetime_stats WHERE id = 1 LIMIT 1")
    fun observe(): Flow<LifetimeStatsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LifetimeStatsEntity)
}

@Dao
interface AppSkipStatsDao {
    @Query("SELECT * FROM app_skip_stats WHERE packageName = :packageName LIMIT 1")
    suspend fun get(packageName: String): AppSkipStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppSkipStatsEntity)

    @Query("SELECT * FROM app_skip_stats ORDER BY skipCount DESC LIMIT 1")
    suspend fun getMostSkipped(): AppSkipStatsEntity?
}
