package com.dicelock.util

import java.security.SecureRandom
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max

object DateUtils {
    private val formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun today(zoneId: ZoneId = ZoneId.systemDefault()): String =
        LocalDate.now(zoneId).format(formatter)

    fun startOfDayMillis(date: String, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        LocalDate.parse(date, formatter).atStartOfDay(zoneId).toInstant().toEpochMilli()

    fun startOfTodayMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long =
        startOfDayMillis(today(zoneId), zoneId)
}

object DiceAssigner {
    private const val DICE_SIZE = 6

    fun assignDiceNumbers(packageNames: List<String>): List<Pair<Int, Int>> {
        return packageNames.mapIndexed { index, _ ->
            val groupIndex = index / DICE_SIZE
            val diceNumber = (index % DICE_SIZE) + 1
            groupIndex to diceNumber
        }
    }
}

class SecureDiceRoller {
    private val random = SecureRandom()

    fun roll(maxInclusive: Int): Int = random.nextInt(maxInclusive) + 1

    fun weightedRoll(
        apps: List<com.dicelock.domain.model.ControlledApp>,
        smartMode: Boolean,
    ): com.dicelock.domain.model.ControlledApp {
        if (apps.isEmpty()) error("No apps available for roll")
        if (!smartMode) {
            return apps[random.nextInt(apps.size)]
        }
        val weights = apps.map { max(it.remainingMinutes, 1) }
        val total = weights.sum()
        var pick = random.nextInt(total)
        apps.forEachIndexed { index, app ->
            pick -= weights[index]
            if (pick < 0) return app
        }
        return apps.last()
    }
}

object TimeFormatter {
    fun formatMinutes(minutes: Int): String {
        if (minutes <= 0) return "0 mins"
        if (minutes < 60) return "$minutes mins"
        val hours = minutes / 60
        val mins = minutes % 60
        return if (mins == 0) "${hours}h" else "${hours}h ${mins}m"
    }
}

object SessionTracker {
    @Volatile
    var activePackage: String? = null

    @Volatile
    var sessionStartMillis: Long = 0L

    fun startSession(packageName: String) {
        activePackage = packageName
        sessionStartMillis = System.currentTimeMillis()
    }

    fun endSession(): Pair<String?, Long> {
        val pkg = activePackage
        val elapsed = if (sessionStartMillis > 0) {
            System.currentTimeMillis() - sessionStartMillis
        } else {
            0L
        }
        activePackage = null
        sessionStartMillis = 0L
        return pkg to elapsed
    }
}

object IntentInterceptor {
    fun shouldIntercept(packageName: String?, controlledPackages: Set<String>): Boolean {
        if (packageName.isNullOrBlank()) return false
        return controlledPackages.contains(packageName)
    }
}

fun Instant.toLocalDateString(zoneId: ZoneId = ZoneId.systemDefault()): String =
    LocalDate.ofInstant(this, zoneId).format(DateTimeFormatter.ISO_LOCAL_DATE)
