package hr.brushy.app.core.time

import hr.brushy.app.testing.ZAGREB
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class DayRulesTest {
    private fun at(s: String, zone: ZoneId = ZAGREB) = LocalDateTime.parse(s).atZone(zone).toInstant()

    @Test fun morningEveningBoundaryAt14() {
        assertEquals(Slot.MORNING, DayRules.slot(LocalTime.of(13, 59, 59)))
        assertEquals(Slot.EVENING, DayRules.slot(LocalTime.of(14, 0)))
    }

    @Test fun eveningMorningBoundaryAt04() {
        assertEquals(Slot.EVENING, DayRules.slot(LocalTime.of(3, 59, 59)))
        assertEquals(Slot.MORNING, DayRules.slot(LocalTime.of(4, 0)))
        assertEquals(Slot.EVENING, DayRules.slot(LocalTime.MIDNIGHT))
    }

    @Test fun afterMidnightBelongsToPreviousEveningButNewCalendarDay() {
        val i = at("2026-12-02T01:30")
        assertEquals(LocalDate.of(2026, 12, 2), DayRules.localDate(i, ZAGREB))
        assertEquals(LocalDate.of(2026, 12, 1), DayRules.slotDate(i, ZAGREB))
        assertEquals(LocalDate.of(2026, 12, 2), DayRules.slotDate(at("2026-12-02T04:00"), ZAGREB))
    }

    @Test fun midnightRollover() {
        assertEquals(LocalDate.of(2026, 12, 1), DayRules.localDate(at("2026-12-01T23:59:59"), ZAGREB))
        assertEquals(LocalDate.of(2026, 12, 2), DayRules.localDate(at("2026-12-02T00:00"), ZAGREB))
    }

    @Test fun dstSpringForwardAndFallBack() {
        // 2026-03-29 02:00 → 03:00 in Zagreb; 03:30 local is still the 29th, morning boundary still 04:00 local.
        val spring = at("2026-03-29T03:30")
        assertEquals(LocalDate.of(2026, 3, 29), DayRules.localDate(spring, ZAGREB))
        assertEquals(Slot.EVENING, DayRules.slot(spring, ZAGREB))
        assertEquals(Slot.MORNING, DayRules.slot(at("2026-03-29T04:00"), ZAGREB))
        // 2026-10-25 03:00 → 02:00; the repeated 02:30 hour stays on the same date.
        val fall = LocalDateTime.parse("2026-10-25T02:30").atZone(ZAGREB).withLaterOffsetAtOverlap().toInstant()
        assertEquals(LocalDate.of(2026, 10, 25), DayRules.localDate(fall, ZAGREB))
        assertEquals(LocalDate.of(2026, 10, 24), DayRules.slotDate(fall, ZAGREB))
    }

    @Test fun timeZoneChangeMovesTheLocalDateOfTheSameInstant() {
        val i = at("2026-12-01T23:30") // 22:30Z
        assertEquals(LocalDate.of(2026, 12, 1), DayRules.localDate(i, ZAGREB))
        assertEquals(LocalDate.of(2026, 12, 2), DayRules.localDate(i, ZoneId.of("Asia/Tokyo")))
    }

    @Test fun isoWeekIdsAcrossYearBoundary() {
        assertEquals("2026-W49", DayRules.weekId(LocalDate.of(2026, 12, 1)))
        assertEquals("2026-W53", DayRules.weekId(LocalDate.of(2026, 12, 31)))
        assertEquals("2026-W53", DayRules.weekId(LocalDate.of(2027, 1, 3)))
        assertEquals("2027-W01", DayRules.weekId(LocalDate.of(2027, 1, 4)))
        assertEquals("2026-W01", DayRules.weekId(LocalDate.of(2025, 12, 29)))
    }

    @Test fun weekDaysAreMondayToSunday() {
        val days = DayRules.weekDays(LocalDate.of(2027, 1, 1))
        assertEquals(LocalDate.of(2026, 12, 28), days.first())
        assertEquals(LocalDate.of(2027, 1, 3), days.last())
        assertEquals(LocalDate.of(2026, 12, 28), DayRules.weekStart(LocalDate.of(2026, 12, 28)))
    }
}
