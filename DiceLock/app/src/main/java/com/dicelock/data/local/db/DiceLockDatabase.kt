package com.dicelock.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dicelock.data.local.dao.AchievementDao
import com.dicelock.data.local.dao.AppSkipStatsDao
import com.dicelock.data.local.dao.ControlledAppDao
import com.dicelock.data.local.dao.DailyUsageDao
import com.dicelock.data.local.dao.LifetimeStatsDao
import com.dicelock.data.local.dao.UnlockHistoryDao

@Database(
    entities = [
        ControlledAppEntity::class,
        UnlockHistoryEntity::class,
        DailyUsageEntity::class,
        AchievementEntity::class,
        LifetimeStatsEntity::class,
        AppSkipStatsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DiceLockDatabase : RoomDatabase() {
    abstract fun controlledAppDao(): ControlledAppDao
    abstract fun unlockHistoryDao(): UnlockHistoryDao
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun achievementDao(): AchievementDao
    abstract fun lifetimeStatsDao(): LifetimeStatsDao
    abstract fun appSkipStatsDao(): AppSkipStatsDao
}
