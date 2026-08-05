package com.dicelock.data.repository

import com.dicelock.data.local.dao.AppSkipStatsDao
import com.dicelock.data.local.dao.ControlledAppDao
import com.dicelock.data.local.dao.DailyUsageDao
import com.dicelock.data.local.dao.LifetimeStatsDao
import com.dicelock.data.local.dao.UnlockHistoryDao
import com.dicelock.data.mapper.toDomain
import com.dicelock.domain.model.StatisticsReport
import com.dicelock.domain.repository.StatisticsRepository
import com.dicelock.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatisticsRepositoryImpl @Inject constructor(
    private val dailyUsageDao: DailyUsageDao,
    private val unlockHistoryDao: UnlockHistoryDao,
    private val controlledAppDao: ControlledAppDao,
    private val lifetimeStatsDao: LifetimeStatsDao,
    private val appSkipStatsDao: AppSkipStatsDao,
) : StatisticsRepository {

    override suspend fun getDailyReport(): StatisticsReport = buildReport(days = 1, "Today")

    override suspend fun getWeeklyReport(): StatisticsReport = buildReport(days = 7, "This Week")

    override suspend fun getMonthlyReport(): StatisticsReport = buildReport(days = 30, "This Month")

    override fun observeLifetimeStats() =
        lifetimeStatsDao.observe().map { it?.toDomain() ?: com.dicelock.domain.model.LifetimeStats(0f, 0, 0, 0) }

    private suspend fun buildReport(days: Int, label: String): StatisticsReport {
        val startDate = LocalDate.now().minusDays(days.toLong() - 1).toString()
        val usage = dailyUsageDao.getSinceDate(startDate).map { it.toDomain() }
        val unlocks = unlockHistoryDao.getSince(DateUtils.startOfDayMillis(startDate))
        val mostUsed = unlocks.groupBy { it.selectedPackage }
            .maxByOrNull { it.value.size }
            ?.key
            ?.let { controlledAppDao.getByPackage(it)?.appName }

        val mostSkipped = appSkipStatsDao.getMostSkipped()?.packageName
            ?.let { controlledAppDao.getByPackage(it)?.appName }

        val lifetime = lifetimeStatsDao.observe().map { it?.toDomain() }.first()
            ?: com.dicelock.domain.model.LifetimeStats(0f, 0, 0, 0)

        val hoursSaved = usage.sumOf { it.hoursSaved.toDouble() }.toFloat()

        return StatisticsReport(
            periodLabel = label,
            mostUsedApp = mostUsed,
            mostSkippedApp = mostSkipped,
            longestStreak = lifetime.longestStreak,
            hoursSaved = hoursSaved,
            productivityGainedHours = hoursSaved * 0.7f,
            dailyUsage = usage,
        )
    }
}
