package hr.brushy.app.core.haptics

import hr.brushy.app.core.haptics.HapticPattern.*
import hr.brushy.app.domain.reward.RewardEvent
import org.junit.Assert.*
import org.junit.Test

class HapticScoreTest {
    @Test fun scoresFollowTheRewardHierarchyAndKeepWrongSoft() {
        val scores = HapticPattern.entries.associateWith { HapticScore.spec(it) }
        assertTrue(scores.values.all { it.beats.isNotEmpty() })
        fun strength(pattern: HapticPattern) = scores.getValue(pattern).beats.sumOf { it.scale.toDouble() }
        val ladder = listOf(CORRECT, BRUSHING_DONE, LEVEL_UP, DIPLOMA)
        ladder.zipWithNext().forEach { (lower, higher) -> assertTrue(strength(lower) < strength(higher)) }
        assertTrue(scores.getValue(WRONG).beats.maxOf { it.scale } < scores.getValue(CORRECT).beats.maxOf { it.scale })
        for ((pattern, score) in scores) {
            assertTrue(score.beats.drop(1).all { it.gap >= 50 || it.gap == 40 })
            assertTrue(score.pulses.drop(1).all { it.gap >= 50 })
            val budget = if (pattern in listOf(STREAK, JOURNEY_STOP, LEVEL_UP, DIPLOMA)) 2400 else 1400
            assertTrue(score.beats.sumOf { it.gap + 100 } <= budget)
            assertTrue(score.pulses.sumOf { it.gap + it.length } <= budget)
        }
    }

    @Test fun eveningKeepsAtMostTwoSoftBeats() {
        for (pattern in HapticPattern.entries) {
            val normal = HapticScore.spec(pattern)
            val quiet = normal.evening(pattern)
            assertTrue(quiet.beats.size <= 2)
            assertTrue(quiet.beats.all { it.primitive in setOf(Primitive.LOW_TICK, Primitive.TICK, Primitive.CLICK) })
            assertEquals((normal.beats.first().scale * 0.6f).coerceAtLeast(.25f), quiet.beats.first().scale, 0f)
            assertEquals((normal.beats.last().scale * 0.6f).coerceAtLeast(.25f), quiet.beats.last().scale, 0f)
            assertTrue(quiet.pulses.size <= 2)
            val budget = if (pattern == BRUSHING_DONE) 750 else 1000
            assertTrue(quiet.beats.sumOf { it.gap + 100 } <= budget)
        }
    }

    @Test fun selectsHighestUsableTierForEachScore() {
        val all = Primitive.entries.toSet()
        val correct = HapticScore.spec(CORRECT)
        val wrong = HapticScore.spec(WRONG)
        assertEquals(HapticTier.COMPOSITION, HapticCapabilities(35, true, true, all).tier(correct))
        assertEquals(HapticTier.AMPLITUDE, HapticCapabilities(35, true, true, setOf(Primitive.TICK)).tier(correct))
        assertEquals(HapticTier.ON_OFF, HapticCapabilities(26, true, false, emptySet()).tier(correct))
        assertEquals(HapticTier.VIEW, HapticCapabilities(26, true, false, emptySet(), permission = false).tier(correct))
        assertEquals(HapticTier.SILENT, HapticCapabilities(26, true, false, emptySet()).tier(wrong))
        assertEquals(HapticTier.SILENT, HapticCapabilities(35, false, true, all).tier(correct))
        assertEquals(HapticTier.AMPLITUDE, HapticCapabilities(30, true, true, all).tier(wrong))
        // The owner's OPPO: no primitives, no amplitude control, only the maker's preset effects.
        val oppo = HapticCapabilities(34, true, false, emptySet(), presets = setOf(Preset.TICK, Preset.CLICK, Preset.DOUBLE, Preset.HEAVY))
        assertEquals(HapticTier.PRESET, oppo.tier(correct))
        assertEquals(HapticTier.PRESET, oppo.tier(HapticScore.spec(HapticPattern.KEY_DOWN)))
        assertEquals(HapticTier.SILENT, oppo.tier(HapticScore.spec(HapticPattern.KEY_UP)))
    }

    @Test fun partialPresetSupportFallsBackInsteadOfSilencingRewards() {
        for (amplitude in listOf(false, true)) {
            val phone = HapticCapabilities(35, true, amplitude, emptySet(), presets = setOf(Preset.CLICK))
            val expected = if (amplitude) HapticTier.AMPLITUDE else HapticTier.ON_OFF
            assertEquals(expected, phone.tier(HapticScore.spec(CORRECT)))
            assertEquals(expected, phone.tier(HapticScore.spec(BRUSHING_DONE)))
            assertEquals(HapticTier.PRESET, phone.tier(HapticScore.spec(COUNTDOWN_GO)))
            assertEquals(HapticTier.PRESET, phone.tier(HapticScore.spec(KEY_DOWN)))
            assertEquals(HapticTier.SILENT, phone.tier(HapticScore.spec(KEY_UP)))
        }
        val phone = HapticCapabilities(35, true, false, emptySet(), presets = setOf(Preset.CLICK))
        assertEquals(HapticTier.VIEW, phone.tier(HapticScore.spec(COUNT_DONE)))
    }

    @Test fun rewardEventsUseTheirNamedPatterns() {
        assertEquals(
            mapOf(
                RewardEvent.CORRECT_ANSWER to CORRECT, RewardEvent.PURCHASE to PURCHASE,
                RewardEvent.EQUIP to EQUIP, RewardEvent.FINISHED_BRUSHING to BRUSHING_DONE,
                RewardEvent.STREAK to STREAK, RewardEvent.JOURNEY_STOP to JOURNEY_STOP,
                RewardEvent.LEVEL_UP to LEVEL_UP, RewardEvent.DIPLOMA to DIPLOMA,
                RewardEvent.DAILY_QUIZ to DAILY_QUIZ, RewardEvent.QUIZ_LEVEL to QUIZ_LEVEL_DONE,
            ),
            RewardEvent.entries.associateWith { it.toPattern() },
        )
    }

    @Test fun rampsAndCountdownIncreaseInStrength() {
        val ramp = listOf(0f, .5f, 1f).map { HapticScore.spec(COUNT_TICK, it).beats.single().scale }
        assertEquals(listOf(.25f, .5f, .75f), ramp)
        val countdown = listOf(0f, .5f, 1f).map { HapticScore.spec(COUNTDOWN_TICK, it).pulses.single().amplitude }
        assertEquals(listOf(50, 80, 110), countdown)
        assertEquals(listOf(Primitive.QUICK_RISE, Primitive.CLICK), HapticScore.spec(COUNT_DONE, bar = true).beats.map { it.primitive })
    }
}
