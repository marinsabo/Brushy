package hr.brushy.app.feature

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.domain.timer.TimerEngine
import hr.brushy.app.domain.timer.BrushingSurface
import hr.brushy.app.feature.timer.AudioCue
import hr.brushy.app.feature.timer.TimerAudio
import hr.brushy.app.feature.timer.BrushingEnding
import hr.brushy.app.feature.timer.TimerOutcome
import hr.brushy.app.feature.timer.TimerViewModel
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import hr.brushy.app.core.time.Slot
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest {
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-01T08:00"))
    private val world = FakeWorld(clock)

    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.vm(
        saved: SavedStateHandle = SavedStateHandle(),
        minutes: Int = 2,
        claimSideHint: suspend () -> Boolean = { false },
        playAudio: suspend (TimerAudio) -> Unit = {},
        start: Boolean = true,
        pro: Boolean = false,
        rewardAvailable: Boolean = true,
    ): TimerViewModel {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        return TimerViewModel(
            saved, { scope -> TimerEngine(scope, clock, testScheduler.timeSource) }, world.brushing, { minutes }, clock, claimSideHint, playAudio = playAudio,
            proBrushing = { pro }, rewardAvailable = { _, _ -> rewardAvailable },
        ).also {
            runCurrent()
            if (start && it.ui.value.ready) {
                it.startCountdown()
                advance(3)
            }
        }
    }

    /** Moves virtual time and the wall clock together. */
    private fun TestScope.advance(seconds: Int) {
        clock.advance(java.time.Duration.ofSeconds(seconds.toLong()))
        advanceTimeBy(seconds.seconds)
        runCurrent()
    }

    @Test fun waitsUntilCountdownCompletesAndCancelsCountdownInBackground() = runTest {
        val played = mutableListOf<AudioCue>()
        val vm = vm(start = false, playAudio = { played.addAll(it.cues) })
        advance(40)
        assertTrue(vm.ui.value.ready)
        assertTrue(world.sessions.isEmpty())

        vm.startCountdown()
        advance(2)
        assertEquals(1, vm.ui.value.countdown)
        vm.onBackground()
        advance(10)
        assertTrue(vm.ui.value.ready)
        assertEquals(null, vm.ui.value.countdown)

        assertTrue(played.isEmpty())

        vm.onForeground()
        vm.startCountdown()
        advance(2)
        assertTrue(played.isEmpty())
        advance(1)
        assertEquals(listOf(AudioCue.START), played)
        assertFalse(vm.ui.value.ready)
        assertEquals(120, vm.ui.value.remainingSec)
    }

    @Test fun hintStaysWithTheRestoredFirstQuadrantAndEndsAtTheNextQuadrant() = runTest {
        val saved = SavedStateHandle()
        val first = vm(saved, claimSideHint = { true })
        assertTrue(first.ui.value.showSideHint)
        advance(10)
        first.onBackground()
        runCurrent()

        val restored = vm(saved, claimSideHint = { error("Restoring a session must not claim the hint again") })
        assertTrue(restored.ui.value.showSideHint)
        restored.togglePause()
        advance(21)
        assertEquals(Quadrant.UPPER_LEFT, restored.ui.value.quadrant)
        assertFalse(restored.ui.value.showSideHint)
        assertFalse(vm().ui.value.showSideHint)
    }

    @Test fun fullSessionCreditsOnce() = runTest {
        val vm = vm()
        vm.outcome.test {
            advance(31)
            assertEquals(25, vm.ui.value.pendingZubici)
            assertEquals(Quadrant.UPPER_LEFT, vm.ui.value.quadrant)
            assertEquals(0, world.balance()) // pending only, nothing credited while brushing
            advance(90)
            assertEquals(TimerOutcome.Finished(100, true), awaitItem())
            advance(600)
            expectNoEvents()
        }
        assertEquals(1, world.sessions.size)
        assertTrue(world.sessions.single().completed)
        assertEquals(100, world.total(LedgerReason.BRUSHING))
    }

    @Test fun audioFollowsActiveTimeAndNamesTheNewQuadrantBeforeHalfway() = runTest {
        val cues = mutableListOf<TimerAudio>()
        val vm = vm(minutes = 3, playAudio = { cues.add(it) })
        advance(45)
        vm.togglePause()
        advance(90)
        assertEquals(
            listOf(TimerAudio(UiSound.ZONE_1, listOf(AudioCue.START)), TimerAudio(UiSound.ZONE_3, listOf(AudioCue.UPPER_LEFT))),
            cues,
        )
        vm.togglePause()
        advance(125)
        assertEquals(
            listOf(
                TimerAudio(UiSound.ZONE_1, listOf(AudioCue.START)),
                TimerAudio(UiSound.ZONE_3, listOf(AudioCue.UPPER_LEFT)),
                TimerAudio(UiSound.ZONE_4, listOf(AudioCue.LOWER_RIGHT, AudioCue.HALFWAY)),
                TimerAudio(UiSound.ZONE_6, listOf(AudioCue.LOWER_LEFT)),
                TimerAudio(null, listOf(AudioCue.LAST_TEN)),
            ),
            cues,
        )
        advance(10)
        assertEquals(listOf(UiSound.COUNTDOWN_3, UiSound.COUNTDOWN_2, UiSound.COUNTDOWN_1), cues.drop(5).map { it.sound })
        assertEquals(8, cues.size)
    }

    @Test fun proModeCuesEveryZoneAndKeepsTheSessionLength() = runTest {
        val audio = mutableListOf<TimerAudio>()
        val vm = vm(pro = true, playAudio = { audio.add(it) })
        assertEquals(BrushingSurface.OUTER, vm.ui.value.surface)
        advance(14)
        assertEquals(BrushingSurface.INNER, vm.ui.value.surface)
        advance(97)
        assertEquals(BrushingSurface.FINISH, vm.ui.value.surface)
        advance(10)
        val cues = audio.map { it.cues }.filter { it.isNotEmpty() }
        assertEquals(
            listOf(
                UiSound.ZONE_1, UiSound.ZONE_2, UiSound.ZONE_3, UiSound.ZONE_4, UiSound.ZONE_5, null, UiSound.ZONE_6,
                UiSound.ZONE_7, UiSound.ZONE_8, UiSound.ZONE_9, UiSound.COUNTDOWN_3, UiSound.COUNTDOWN_2, UiSound.COUNTDOWN_1,
            ),
            audio.map { it.sound },
        )
        assertEquals(
            listOf(
                listOf(AudioCue.START), listOf(AudioCue.PRO_INNER),
                listOf(AudioCue.UPPER_LEFT), listOf(AudioCue.PRO_INNER),
                listOf(AudioCue.LOWER_RIGHT), listOf(AudioCue.HALFWAY), listOf(AudioCue.PRO_INNER),
                listOf(AudioCue.LOWER_LEFT), listOf(AudioCue.PRO_INNER),
                listOf(AudioCue.PRO_FINISH),
            ),
            cues,
        )
        assertEquals(1, world.sessions.size)
        assertTrue(world.sessions.single().completed)
        assertEquals(120, world.sessions.single().durationSec)
        assertEquals(100, world.total(LedgerReason.BRUSHING))
    }

    @Test fun backgroundCancelsPlaybackAndRestoreSkipsOldCues() = runTest {
        val saved = SavedStateHandle()
        var cancelled = false
        val first = vm(saved, playAudio = {
            try {
                kotlinx.coroutines.awaitCancellation()
            } finally {
                cancelled = true
            }
        })
        advance(65)
        cancelled = false
        first.onBackground()
        runCurrent()
        assertTrue(cancelled)

        val cues = mutableListOf<AudioCue>()
        val restored = vm(saved, playAudio = { cues.addAll(it.cues) })
        assertTrue(cues.isEmpty())
        restored.togglePause()
        advance(45)
        assertEquals(listOf(AudioCue.LOWER_LEFT, AudioCue.LAST_TEN), cues)
        restored.requestQuit()
        restored.confirmQuit()
        runCurrent()
        assertEquals(2, cues.size)
    }

    @Test fun secondSessionInSlotEndsWithZero() = runTest {
        world.brush(LocalDateTime.parse("2026-12-01T07:30"))
        clock.setLocal(LocalDateTime.parse("2026-12-01T08:00"))
        val vm = vm()
        vm.outcome.test {
            advance(121)
            assertEquals(TimerOutcome.Finished(0, false), awaitItem())
        }
        assertEquals(100, world.balance())
    }

    @Test fun abandonCreditsNothing() = runTest {
        val vm = vm()
        vm.outcome.test {
            advance(65)
            vm.requestQuit()
            runCurrent()
            assertTrue(vm.ui.value.confirmQuit)
            assertTrue(vm.ui.value.paused)
            vm.confirmQuit()
            runCurrent()
            assertEquals(TimerOutcome.Abandoned, awaitItem())
        }
        assertEquals(0, world.balance())
        assertFalse(world.sessions.single().completed)
        assertEquals(2, world.sessions.single().completedQuadrants)
        assertTrue(world.streakDays().isEmpty())
    }

    @Test fun nastaviPranjeResumes() = runTest {
        val vm = vm()
        advance(10)
        vm.requestQuit()
        advance(100)
        assertEquals(110, vm.ui.value.remainingSec)
        vm.dismissQuit()
        runCurrent()
        assertFalse(vm.ui.value.paused)
        advance(10)
        assertEquals(100, vm.ui.value.remainingSec)
    }

    @Test fun pauseAndResume() = runTest {
        val vm = vm()
        advance(20)
        vm.togglePause()
        runCurrent()
        assertTrue(vm.ui.value.paused)
        advance(300)
        assertEquals(100, vm.ui.value.remainingSec)
        vm.togglePause()
        runCurrent()
        assertFalse(vm.ui.value.paused)
        vm.outcome.test {
            advance(101)
            assertEquals(TimerOutcome.Finished(100, true), awaitItem())
        }
    }

    @Test fun backgroundAutoPausesAndStaysPaused() = runTest {
        val vm = vm()
        advance(40)
        vm.onBackground()
        runCurrent()
        assertTrue(vm.ui.value.paused)
        advance(3_600)
        assertTrue(vm.ui.value.paused)
        assertEquals(80, vm.ui.value.remainingSec)
        assertTrue(world.sessions.isEmpty())
    }

    @Test fun backgroundDuringQuitConfirmationKeepsTimerPausedWhenDialogCloses() = runTest {
        val vm = vm()
        advance(10)
        vm.requestQuit()
        vm.onBackground()
        vm.onForeground()
        vm.dismissQuit()
        advance(10)
        assertTrue(vm.ui.value.paused)
        assertEquals(110, vm.ui.value.remainingSec)
    }

    @Test fun threeMinuteSettingIsUsed() = runTest {
        val vm = vm(minutes = 3)
        assertEquals(180, vm.ui.value.remainingSec)
        advance(46)
        assertEquals(Quadrant.UPPER_LEFT, vm.ui.value.quadrant)
    }

    @Test fun processDeathRestoresPausedAndStillCreditsOnce() = runTest {
        val saved = SavedStateHandle()
        val first = vm(saved)
        advance(70)
        // Process dies (its engine stops ticking); a new ViewModel gets the same saved state.
        first.onBackground()
        runCurrent()
        val startZone = clock.zoneId
        clock.zoneId = ZoneId.of("America/New_York")
        val restored = vm(saved)
        assertTrue(restored.ui.value.paused)
        assertEquals(50, restored.ui.value.remainingSec)
        assertEquals(2, restored.ui.value.completedQuadrants)
        restored.togglePause()
        runCurrent()
        restored.outcome.test {
            advance(51)
            // 08:02 in Zagreb is 02:02 in New York. The ending follows the current local time.
            assertEquals(TimerOutcome.Finished(100, true, ending = BrushingEnding.BEDTIME), awaitItem())
        }
        assertEquals(1, world.sessions.size)
        assertEquals(startZone, world.sessions.single().zoneId)
        assertEquals(Slot.MORNING, world.sessions.single().slot)
        assertEquals(100, world.balance())
    }

    @Test fun repeatSessionShowsATickInsteadOfCoins() = runTest {
        val vm = vm(rewardAvailable = false)
        assertTrue(vm.ui.value.rewardTaken)
        advance(31)
        assertEquals(1, vm.ui.value.completedQuadrants)
        assertEquals(0, vm.ui.value.pendingZubici)
    }

    @Test fun pausedSessionResumedNextMorningIsAbandonedAndStartsOver() = runTest {
        clock.setLocal(LocalDateTime.parse("2026-12-01T20:00"))
        val vm = vm()
        advance(40)
        vm.onBackground()
        runCurrent()
        clock.setLocal(LocalDateTime.parse("2026-12-02T07:00"))
        vm.onForeground()
        vm.togglePause()
        runCurrent()
        assertTrue(vm.ui.value.ready)
        assertEquals(0, world.balance())
        assertFalse(world.sessions.single().completed)
        assertTrue(world.streakDays().isEmpty())
    }

    @Test fun longPauseInTheSameSlotAlsoStartsOver() = runTest {
        val vm = vm()
        advance(40)
        vm.togglePause()
        runCurrent()
        advance(11 * 60)
        vm.togglePause()
        runCurrent()
        assertTrue(vm.ui.value.ready)
        assertFalse(world.sessions.single().completed)
    }
}
