package com.dicelock.util

import com.dicelock.domain.model.ControlledApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceAssignerTest {
    @Test
    fun assignDiceNumbers_supportsMoreThanSixApps() {
        val packages = (1..8).map { "app$it" }
        val assignments = DiceAssigner.assignDiceNumbers(packages)

        assertEquals(8, assignments.size)
        assertEquals(0 to 1, assignments[0])
        assertEquals(0 to 6, assignments[5])
        assertEquals(1 to 1, assignments[6])
        assertEquals(1 to 2, assignments[7])
    }
}

class SecureDiceRollerTest {
    private val roller = SecureDiceRoller()

    @Test
    fun roll_returnsValueWithinRange() {
        repeat(100) {
            val value = roller.roll(6)
            assertTrue(value in 1..6)
        }
    }

    @Test
    fun weightedRoll_favorsRemainingTimeInSmartMode() {
        val apps = listOf(
            ControlledApp("a", "A", 0, 1, 30, 30, 0, true),
            ControlledApp("b", "B", 0, 2, 30, 1, 29, true),
        )
        val picks = buildList {
            repeat(200) { add(roller.weightedRoll(apps, smartMode = true).packageName) }
        }
        assertTrue(picks.count { it == "a" } > picks.count { it == "b" })
    }
}

class TimeFormatterTest {
    @Test
    fun formatMinutes_handlesZeroAndHours() {
        assertEquals("0 mins", TimeFormatter.formatMinutes(0))
        assertEquals("45 mins", TimeFormatter.formatMinutes(45))
        assertEquals("1h 15m", TimeFormatter.formatMinutes(75))
    }
}
