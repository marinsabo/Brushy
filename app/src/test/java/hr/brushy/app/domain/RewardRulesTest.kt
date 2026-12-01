package hr.brushy.app.domain

import hr.brushy.app.domain.economy.RewardRules
import org.junit.Assert.assertEquals
import org.junit.Test

class RewardRulesTest {
    @Test fun streakBonusTable() {
        val expected = mapOf(7 to 25, 14 to 50, 21 to 25, 28 to 25, 30 to 100, 35 to 25, 42 to 25, 60 to 100, 90 to 100, 210 to 100)
        expected.forEach { (day, bonus) -> assertEquals("day $day", bonus, RewardRules.streakBonus(day)) }
        listOf(0, 1, 6, 8, 13, 15, 29, 31, 61).forEach { assertEquals("day $it", 0, RewardRules.streakBonus(it)) }
    }

    @Test fun sessionRewardIsFourQuadrants() {
        assertEquals(100, RewardRules.PER_SESSION)
    }
}
