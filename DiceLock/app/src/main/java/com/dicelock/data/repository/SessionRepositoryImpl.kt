package com.dicelock.data.repository

import com.dicelock.data.local.dao.ControlledAppDao
import com.dicelock.data.local.dao.DailyUsageDao
import com.dicelock.data.local.db.DailyUsageEntity
import com.dicelock.domain.repository.SessionRepository
import com.dicelock.util.DateUtils
import com.dicelock.util.SessionTracker
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val controlledAppDao: ControlledAppDao,
    private val dailyUsageDao: DailyUsageDao,
) : SessionRepository {

    override suspend fun onAppForeground(packageName: String) {
        SessionTracker.startSession(packageName)
    }

    override suspend fun onAppBackground() {
        val (packageName, elapsedMillis) = SessionTracker.endSession()
        if (packageName == null || elapsedMillis <= 0) return

        val minutes = ceil(elapsedMillis / 60_000.0).toInt().coerceAtLeast(1)
        val app = controlledAppDao.getByPackage(packageName) ?: return
        val used = (app.usedMinutesToday + minutes).coerceAtMost(app.dailyAllocationMinutes)
        val remaining = (app.dailyAllocationMinutes - used).coerceAtLeast(0)
        controlledAppDao.update(
            app.copy(
                usedMinutesToday = used,
                remainingMinutes = remaining,
            ),
        )

        val today = DateUtils.today()
        val existing = dailyUsageDao.getByDate(today)
        dailyUsageDao.upsert(
            DailyUsageEntity(
                date = today,
                totalScreenTimeMinutes = (existing?.totalScreenTimeMinutes ?: 0) + minutes,
                unlockCount = existing?.unlockCount ?: 0,
                hoursSaved = existing?.hoursSaved ?: 0f,
            ),
        )
    }

    override suspend fun isTimeUp(packageName: String): Boolean {
        val app = controlledAppDao.getByPackage(packageName) ?: return true
        return app.remainingMinutes <= 0
    }
}
