package com.dicelock.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.dicelock.data.local.dao.ControlledAppDao
import com.dicelock.data.local.dao.DailyUsageDao
import com.dicelock.data.mapper.toDomain
import com.dicelock.data.mapper.toEntity
import com.dicelock.domain.model.ControlledApp
import com.dicelock.domain.model.InstalledAppInfo
import com.dicelock.domain.repository.AppRepository
import com.dicelock.util.DiceAssigner
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val controlledAppDao: ControlledAppDao,
    private val dailyUsageDao: DailyUsageDao,
) : AppRepository {

    override fun observeControlledApps(): Flow<List<ControlledApp>> =
        controlledAppDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeEnabledApps(): Flow<List<ControlledApp>> =
        controlledAppDao.observeEnabled().map { list -> list.map { it.toDomain() } }

    override suspend fun getControlledApp(packageName: String): ControlledApp? =
        controlledAppDao.getByPackage(packageName)?.toDomain()

    override suspend fun saveSelectedApps(apps: List<InstalledAppInfo>) {
        val assignments = DiceAssigner.assignDiceNumbers(apps.map { it.packageName })
        val entities = apps.mapIndexed { index, app ->
            val (group, number) = assignments[index]
            ControlledApp(
                packageName = app.packageName,
                appName = app.appName,
                diceGroupIndex = group,
                diceNumber = number,
                dailyAllocationMinutes = 30,
                remainingMinutes = 30,
                usedMinutesToday = 0,
                isEnabled = true,
            ).toEntity()
        }
        controlledAppDao.upsertAll(entities)
    }

    override suspend fun updateDailyAllocations(allocations: Map<String, Int>) {
        allocations.forEach { (packageName, minutes) ->
            val existing = controlledAppDao.getByPackage(packageName) ?: return@forEach
            controlledAppDao.update(
                existing.copy(
                    dailyAllocationMinutes = minutes,
                    remainingMinutes = minutes - existing.usedMinutesToday,
                ),
            )
        }
    }

    override suspend fun consumeMinutes(packageName: String, minutes: Int) {
        val app = controlledAppDao.getByPackage(packageName) ?: return
        val used = (app.usedMinutesToday + minutes).coerceAtMost(app.dailyAllocationMinutes)
        val remaining = (app.dailyAllocationMinutes - used).coerceAtLeast(0)
        controlledAppDao.update(
            app.copy(
                usedMinutesToday = used,
                remainingMinutes = remaining,
            ),
        )
    }

    override suspend fun resetDailyData() {
        controlledAppDao.resetDailyLimits()
    }

    override suspend fun getInstalledLaunchableApps(): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .asSequence()
            .mapNotNull { resolveInfo ->
                val packageName = resolveInfo.activityInfo.packageName
                if (packageName == context.packageName) return@mapNotNull null
                val label = resolveInfo.loadLabel(pm).toString()
                InstalledAppInfo(packageName = packageName, appName = label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
            .toList()
    }
}
