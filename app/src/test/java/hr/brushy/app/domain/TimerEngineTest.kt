package hr.brushy.app.domain

import app.cash.turbine.test
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.domain.timer.TimerEngine
import hr.brushy.app.domain.timer.TimerEvent
import hr.brushy.app.domain.timer.TimerState
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class TimerEngineTest {
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-01T08:00"))

    private fun TestScope.engine() = TimerEngine(backgroundScope, clock, testScheduler.timeSource)

    private fun TestScope.advance(seconds: Int) {
        advanceTimeBy(seconds.seconds)
        runCurrent()
    }

    @Test fun runsFourQuadrantsInResearchOrderAndCompletes() = runTest {
        val e = engine()
        assertEquals(TimerState.Idle, e.state.value)
        e.start(2)
        val first = e.state.value as TimerState.Running
        assertEquals(Quadrant.UPPER_RIGHT, first.quadrant)
        assertEquals(120.seconds, first.remaining)
        advance(31)
        assertEquals(Quadrant.UPPER_LEFT, (e.state.value as TimerState.Running).quadrant)
        assertEquals(25, (e.state.value as TimerState.Running).pendingZubici)
        advance(30)
        assertEquals(Quadrant.LOWER_RIGHT, (e.state.value as TimerState.Active).quadrant)
        advance(30)
        assertEquals(Quadrant.LOWER_LEFT, (e.state.value as TimerState.Active).quadrant)
        clock.advance(java.time.Duration.ofSeconds(120))
        advance(30)
        val done = e.state.value as TimerState.Completed
        assertEquals(4, done.result.completedQuadrants)
        assertTrue(done.result.completed)
        assertEquals(120, done.result.brushedSec)
    }

    @Test fun emitsQuadrantEvents() = runTest {
        val e = engine()
        e.events.test {
            e.start(2)
            advance(121)
            assertEquals((1..4).map { TimerEvent.QuadrantFinished(Quadrant.entries[it - 1], it) }, List(4) { awaitItem() })
        }
    }

    @Test fun pauseFreezesTimeAndResumeContinues() = runTest {
        val e = engine()
        e.start(2)
        advance(20)
        e.pause()
        val paused = e.state.value as TimerState.Paused
        advance(600)
        assertEquals(paused, e.state.value)
        e.togglePause()
        assertTrue(e.state.value is TimerState.Running)
        advance(15)
        assertEquals(Quadrant.UPPER_LEFT, (e.state.value as TimerState.Active).quadrant)
        advance(85)
        assertTrue(e.state.value is TimerState.Completed)
    }

    @Test fun abandonKeepsCompletedQuadrants() = runTest {
        val e = engine()
        e.start(2)
        advance(65)
        e.abandon()
        val result = (e.state.value as TimerState.Abandoned).result
        assertEquals(2, result.completedQuadrants)
        assertEquals(false, result.completed)
        advance(120)
        assertTrue(e.state.value is TimerState.Abandoned)
    }

    @Test fun threeMinuteSessionHas45SecondQuadrants() = runTest {
        val e = engine()
        e.start(3)
        advance(44)
        assertEquals(Quadrant.UPPER_RIGHT, (e.state.value as TimerState.Active).quadrant)
        advance(2)
        assertEquals(Quadrant.UPPER_LEFT, (e.state.value as TimerState.Active).quadrant)
        advance(140)
        assertTrue(e.state.value is TimerState.Completed)
    }

    @Test fun wallClockJumpDoesNotAffectRunningSession() = runTest {
        val e = engine()
        e.start(2)
        clock.advance(java.time.Duration.ofHours(-1)) // DST fall-back / manual time change
        advance(60)
        assertEquals(60.seconds, (e.state.value as TimerState.Active).remaining)
    }
}
