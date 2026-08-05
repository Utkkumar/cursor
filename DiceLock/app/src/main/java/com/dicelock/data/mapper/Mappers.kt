package com.dicelock.data.mapper

import com.dicelock.data.local.db.AchievementEntity
import com.dicelock.data.local.db.ControlledAppEntity
import com.dicelock.data.local.db.DailyUsageEntity
import com.dicelock.data.local.db.LifetimeStatsEntity
import com.dicelock.data.local.db.UnlockHistoryEntity
import com.dicelock.domain.model.Achievement
import com.dicelock.domain.model.ControlledApp
import com.dicelock.domain.model.DailyUsageSnapshot
import com.dicelock.domain.model.LifetimeStats
import com.dicelock.domain.model.UnlockHistoryEntry

fun ControlledAppEntity.toDomain(): ControlledApp = ControlledApp(
    packageName = packageName,
    appName = appName,
    diceGroupIndex = diceGroupIndex,
    diceNumber = diceNumber,
    dailyAllocationMinutes = dailyAllocationMinutes,
    remainingMinutes = remainingMinutes,
    usedMinutesToday = usedMinutesToday,
    isEnabled = isEnabled,
)

fun ControlledApp.toEntity(): ControlledAppEntity = ControlledAppEntity(
    packageName = packageName,
    appName = appName,
    diceGroupIndex = diceGroupIndex,
    diceNumber = diceNumber,
    dailyAllocationMinutes = dailyAllocationMinutes,
    remainingMinutes = remainingMinutes,
    usedMinutesToday = usedMinutesToday,
    isEnabled = isEnabled,
)

fun UnlockHistoryEntity.toDomain(): UnlockHistoryEntry = UnlockHistoryEntry(
    id = id,
    timestamp = timestamp,
    requestedPackage = requestedPackage,
    selectedPackage = selectedPackage,
    diceGroupIndex = diceGroupIndex,
    diceResult = diceResult,
    grantedMinutes = grantedMinutes,
)

fun DailyUsageEntity.toDomain(): DailyUsageSnapshot = DailyUsageSnapshot(
    date = date,
    totalScreenTimeMinutes = totalScreenTimeMinutes,
    unlockCount = unlockCount,
    hoursSaved = hoursSaved,
)

fun AchievementEntity.toDomain(): Achievement = Achievement(
    id = id,
    title = title,
    description = description,
    unlockedAt = unlockedAt,
    iconName = iconName,
)

fun LifetimeStatsEntity.toDomain(): LifetimeStats = LifetimeStats(
    totalHoursSaved = totalHoursSaved,
    longestStreak = longestStreak,
    currentStreak = currentStreak,
    totalRolls = totalRolls,
)

fun defaultLifetimeStats(): LifetimeStatsEntity = LifetimeStatsEntity(
    totalHoursSaved = 0f,
    longestStreak = 0,
    currentStreak = 0,
    totalRolls = 0,
)
