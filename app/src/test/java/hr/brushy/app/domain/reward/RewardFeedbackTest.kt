package hr.brushy.app.domain.reward

import hr.brushy.app.domain.streak.StreakCalculator
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardFeedbackTest {
    @Test fun achievementsChooseConsistentIntensityAndBedtimeSoftensCelebrations() {
        val light = setOf(RewardEvent.CORRECT_ANSWER, RewardEvent.PURCHASE, RewardEvent.EQUIP)
        for (event in RewardEvent.entries) {
            val day = RewardFeedback(event)
            val night = RewardFeedback(event, bedtime = true)
            val intensity = when (event) {
                in light -> RewardIntensity.LIGHT
                RewardEvent.FINISHED_BRUSHING -> RewardIntensity.BRUSHING
                else -> RewardIntensity.MILESTONE
            }
            assertEquals(intensity, event.intensity)
            assertTrue(day.durationMillis in 1..3000)
            assertTrue(night.durationMillis in 1..day.durationMillis)
            if (event in light) {
                assertEquals(0f, day.volume, 0f)
                assertEquals(0f, night.volume, 0f)
            } else {
                assertTrue(night.durationMillis < day.durationMillis)
                assertTrue(night.particles < day.particles)
                assertTrue(night.volume < day.volume)
            }
        }
        assertTrue(RewardFeedback(RewardEvent.DIPLOMA).particles > RewardFeedback(RewardEvent.FINISHED_BRUSHING).particles)
    }

    @Test fun oldRecordsAreOnlyCelebratedWhenBeatenExceptAtPathMilestones() {
        val today = LocalDate.of(2026, 12, 3)
        fun run(end: LocalDate, count: Int) = List(count) { end.minusDays(it.toLong()) }
        val old = run(today.minusDays(80), 8)
        assertFalse(StreakCalculator((old + run(today, 8)).toSet()).achievedMilestone(today))
        assertTrue(StreakCalculator((old + run(today, 9)).toSet()).achievedMilestone(today))
        for (length in listOf(7, 14, 30, 66)) {
            val history = run(today.minusDays(80), 70) + run(today, length)
            assertTrue(StreakCalculator(history.toSet()).achievedMilestone(today))
        }
    }

    @Test fun reducedMotionUsesStaticFeedbackAtEveryIntensity() {
        for (event in RewardEvent.entries) {
            assertFalse(RewardFeedback(event).animate(removeAnimations = true))
            assertTrue(RewardFeedback(event).animate(removeAnimations = false))
        }
    }
}
