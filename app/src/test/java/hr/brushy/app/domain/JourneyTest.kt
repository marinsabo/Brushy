package hr.brushy.app.domain

import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.feature.timer.BrushingEnding
import hr.brushy.app.reminders.ReminderKind
import hr.brushy.app.reminders.ReminderRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class JourneyTest {
    @Test fun tripStartsAtWeekFourWithAStopEveryTenToTwelveBrushedDays() {
        assertEquals(Journey.START_DAYS, Journey.stops.first().day)
        assertEquals("vukovar", Journey.stops.first().id)
        Journey.stops.zipWithNext().forEach { (a, b) -> assertTrue(b.day - a.day in 10..12) }
        assertTrue(Journey.stops.last().day in 70..90)
    }

    @Test fun progressOnlyMovesForwardAndTheDiplomaNeeds66BrushedDays() {
        val before = Journey.progress(27)
        assertFalse(before.started)
        assertEquals("vukovar", before.next?.id)
        assertEquals(1, before.daysToNext)
        val start = Journey.progress(28)
        assertTrue(start.started)
        assertEquals("vukovar", start.arrivedToday?.id)
        assertEquals(listOf("vukovar"), start.reached.map { it.id })
        assertNull(Journey.progress(29).arrivedToday)
        assertFalse(Journey.progress(65).diplomaEarned)
        assertEquals(1, Journey.progress(65).daysToDiploma)
        assertTrue(Journey.progress(66).diplomaEarned)
        assertNull(Journey.progress(200).next)
        assertEquals(Journey.stops, Journey.progress(200).reached)
        // Never more stops for fewer days.
        (0..100).zipWithNext().forEach { (a, b) -> assertTrue(Journey.progress(a).reached.size <= Journey.progress(b).reached.size) }
    }

    @Test fun bravoNamesTonightTomorrowOrSleep() {
        assertEquals(BrushingEnding.MORNING, BrushingEnding.of(LocalTime.of(7, 30)))
        assertEquals(BrushingEnding.MORNING, BrushingEnding.of(LocalTime.of(13, 59)))
        assertEquals(BrushingEnding.AFTERNOON, BrushingEnding.of(LocalTime.of(15, 0)))
        assertEquals(BrushingEnding.BEDTIME, BrushingEnding.of(LocalTime.of(18, 0)))
        assertEquals(BrushingEnding.BEDTIME, BrushingEnding.of(LocalTime.of(1, 0)))
    }

    @Test fun maintenanceModeKeepsOnlyTheEveningReminder() {
        assertTrue(ReminderRules.muted(ReminderKind.MORNING, maintenanceMode = true))
        assertFalse(ReminderRules.muted(ReminderKind.EVENING, maintenanceMode = true))
        assertFalse(ReminderRules.muted(ReminderKind.MORNING, maintenanceMode = false))
    }
}
