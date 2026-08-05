package com.dicelock.data.repository

import com.dicelock.data.local.dao.AchievementDao
import com.dicelock.data.local.dao.LifetimeStatsDao
import com.dicelock.data.local.dao.UnlockHistoryDao
import com.dicelock.data.local.db.AchievementEntity
import com.dicelock.data.mapper.toDomain
import com.dicelock.domain.model.Achievement
import com.dicelock.domain.repository.AchievementRepository
import com.dicelock.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao,
    private val lifetimeStatsDao: LifetimeStatsDao,
    private val unlockHistoryDao: UnlockHistoryDao,
) : AchievementRepository {

    override fun observeAchievements(): Flow<List<Achievement>> =
        achievementDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun seedDefaults() {
        achievementDao.upsertAll(defaultAchievements())
    }

    override suspend fun evaluateAndUnlock() {
        val now = System.currentTimeMillis()
        val totalRolls = unlockHistoryDao.countSince(0)
        if (totalRolls >= 1) achievementDao.unlock("first_roll", now)

        val lifetime = lifetimeStatsDao.observe().first()
        if ((lifetime?.totalHoursSaved ?: 0f) >= 10f) achievementDao.unlock("saved_10_hours", now)
        if ((lifetime?.totalHoursSaved ?: 0f) >= 100f) achievementDao.unlock("saved_100_hours", now)
        if ((lifetime?.currentStreak ?: 0) >= 3) achievementDao.unlock("streak_3", now)
        if ((lifetime?.currentStreak ?: 0) >= 7) achievementDao.unlock("streak_7", now)

        val todayUnlocks = unlockHistoryDao.countSince(DateUtils.startOfTodayMillis())
        if (todayUnlocks == 0) achievementDao.unlock("no_social_today", now)
    }

    private fun defaultAchievements(): List<AchievementEntity> = listOf(
        AchievementEntity("first_roll", "First Roll", "Complete your first dice roll.", null, "dice"),
        AchievementEntity("streak_3", "3 Day Streak", "Stay in control for 3 days.", null, "streak"),
        AchievementEntity("streak_7", "7 Day Streak", "One full week of mindful usage.", null, "streak"),
        AchievementEntity("no_social_today", "No Social Media Today", "Skip social apps for a full day.", null, "shield"),
        AchievementEntity("saved_10_hours", "Saved 10 Hours", "Reclaim 10 hours from distractions.", null, "time"),
        AchievementEntity("saved_100_hours", "Saved 100 Hours", "A century of hours saved.", null, "trophy"),
    )
}
