package com.dicelock.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "controlled_apps")
data class ControlledAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val diceGroupIndex: Int,
    val diceNumber: Int,
    val dailyAllocationMinutes: Int,
    val remainingMinutes: Int,
    val usedMinutesToday: Int,
    val isEnabled: Boolean,
)

@Entity(tableName = "unlock_history")
data class UnlockHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val requestedPackage: String,
    val selectedPackage: String,
    val diceGroupIndex: Int,
    val diceResult: Int,
    val grantedMinutes: Int,
)

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey val date: String,
    val totalScreenTimeMinutes: Int,
    val unlockCount: Int,
    val hoursSaved: Float,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val unlockedAt: Long?,
    val iconName: String,
)

@Entity(tableName = "lifetime_stats")
data class LifetimeStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalHoursSaved: Float,
    val longestStreak: Int,
    val currentStreak: Int,
    val totalRolls: Int,
)

@Entity(tableName = "app_skip_stats")
data class AppSkipStatsEntity(
    @PrimaryKey val packageName: String,
    val skipCount: Int,
    val useCount: Int,
)
