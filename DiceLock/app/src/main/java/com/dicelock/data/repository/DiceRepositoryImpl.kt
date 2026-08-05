package com.dicelock.data.repository

import com.dicelock.data.local.dao.AppSkipStatsDao
import com.dicelock.data.local.dao.ControlledAppDao
import com.dicelock.data.local.dao.LifetimeStatsDao
import com.dicelock.data.local.dao.UnlockHistoryDao
import com.dicelock.data.local.datastore.SettingsDataStore
import com.dicelock.data.local.db.AppSkipStatsEntity
import com.dicelock.data.local.db.LifetimeStatsEntity
import com.dicelock.data.local.db.UnlockHistoryEntity
import com.dicelock.data.mapper.defaultLifetimeStats
import com.dicelock.data.mapper.toDomain
import com.dicelock.domain.model.ControlledApp
import com.dicelock.domain.model.DiceRollResult
import com.dicelock.domain.model.UnlockHistoryEntry
import com.dicelock.domain.repository.DiceRepository
import com.dicelock.util.SecureDiceRoller
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiceRepositoryImpl @Inject constructor(
    private val controlledAppDao: ControlledAppDao,
    private val unlockHistoryDao: UnlockHistoryDao,
    private val lifetimeStatsDao: LifetimeStatsDao,
    private val appSkipStatsDao: AppSkipStatsDao,
    private val settingsDataStore: SettingsDataStore,
    private val diceRoller: SecureDiceRoller,
) : DiceRepository {

    override suspend fun rollForApp(requestedPackage: String, allowRollAgain: Boolean): DiceRollResult {
        val requested = controlledAppDao.getByPackage(requestedPackage)
            ?: error("Requested app is not controlled")
        val groupApps = controlledAppDao.getByDiceGroup(requested.diceGroupIndex)
            .map { it.toDomain() }
            .filter { it.remainingMinutes > 0 }

        val eligibleApps = groupApps.ifEmpty {
            controlledAppDao.getByDiceGroup(requested.diceGroupIndex).map { it.toDomain() }
        }

        val settings = settingsDataStore.settings.first()
        val selected = diceRoller.weightedRoll(eligibleApps, settings.smartModeEnabled)
        val diceResult = selected.diceNumber

        return DiceRollResult(
            requestedPackage = requestedPackage,
            selectedApp = selected,
            diceGroupIndex = requested.diceGroupIndex,
            diceResult = diceResult,
            grantedMinutes = selected.remainingMinutes,
            isMatch = selected.packageName == requestedPackage,
        )
    }

    override suspend fun recordUnlock(result: DiceRollResult) {
        unlockHistoryDao.insert(
            UnlockHistoryEntity(
                timestamp = System.currentTimeMillis(),
                requestedPackage = result.requestedPackage,
                selectedPackage = result.selectedApp.packageName,
                diceGroupIndex = result.diceGroupIndex,
                diceResult = result.diceResult,
                grantedMinutes = result.grantedMinutes,
            ),
        )

        val stats = lifetimeStatsDao.observe().first() ?: defaultLifetimeStats()
        lifetimeStatsDao.upsert(stats.copy(totalRolls = stats.totalRolls + 1))

        if (result.isMatch) {
            incrementUseCount(result.selectedApp.packageName)
        } else {
            incrementSkipCount(result.requestedPackage)
            incrementUseCount(result.selectedApp.packageName)
        }
    }

    override fun observeRecentUnlocks(limit: Int): Flow<List<UnlockHistoryEntry>> =
        unlockHistoryDao.observeRecent(limit).map { entries -> entries.map { it.toDomain() } }

    private suspend fun incrementSkipCount(packageName: String) {
        val current = appSkipStatsDao.get(packageName)
        appSkipStatsDao.upsert(
            AppSkipStatsEntity(
                packageName = packageName,
                skipCount = (current?.skipCount ?: 0) + 1,
                useCount = current?.useCount ?: 0,
            ),
        )
    }

    private suspend fun incrementUseCount(packageName: String) {
        val current = appSkipStatsDao.get(packageName)
        appSkipStatsDao.upsert(
            AppSkipStatsEntity(
                packageName = packageName,
                skipCount = current?.skipCount ?: 0,
                useCount = (current?.useCount ?: 0) + 1,
            ),
        )
    }
}
