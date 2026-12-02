package hr.brushy.app.domain

import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.StreakCalculator
import hr.brushy.app.testing.ZAGREB
import hr.brushy.app.testing.daysUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class StreakCalculatorTest {
    private val today = LocalDate.of(2026, 12, 3) // Thursday

    @Test fun todayNeverBreaksTheStreak() {
        val calc = StreakCalculator(today.minusDays(3).daysUntil(today.minusDays(1)).toSet())
        assertEquals(3, calc.current(today))
        assertEquals(4, StreakCalculator(today.minusDays(3).daysUntil(today).toSet()).current(today))
    }

    @Test fun missingYesterdayMeansZero() {
        assertEquals(0, StreakCalculator(setOf(today.minusDays(2))).current(today))
        assertEquals(0, StreakCalculator(emptySet()).current(today))
    }

    @Test fun midnightRolloverUsesStoredLocalDate() {
        fun session(s: String) = LocalDateTime.parse(s).atZone(ZAGREB).toInstant().let {
            BrushingRecord.create(it, it.plusSeconds(120), ZAGREB, 120, 4, true)
        }
        val days = listOf(session("2026-12-01T23:59"), session("2026-12-02T00:01")).map { it.localDate }.toSet()
        assertEquals(setOf(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2)), days)
        assertEquals(2, StreakCalculator(days).current(LocalDate.of(2026, 12, 2)))
    }

    @Test fun timeZoneChangeKeepsRecordedDays() {
        // Brushed at 23:30 in Zagreb on Dec 1 and Dec 2, then flew to New York.
        val days = listOf("2026-12-01T23:30", "2026-12-02T23:30").map { s ->
            LocalDateTime.parse(s).atZone(ZAGREB).toInstant().let { BrushingRecord.create(it, it, ZAGREB, 120, 4, true).localDate }
        }.toSet()
        // In New York it is still Dec 2 evening when the Zagreb session of Dec 2 happened → streak 2, not broken.
        val nyToday = LocalDateTime.parse("2026-12-02T23:30").atZone(ZAGREB).withZoneSameInstant(ZoneId.of("America/New_York")).toLocalDate()
        assertEquals(LocalDate.of(2026, 12, 2), nyToday)
        assertEquals(2, StreakCalculator(days).current(nyToday))
        // Flying east (Tokyo) the next local date may be "today" without a session yet: still 2.
        assertEquals(2, StreakCalculator(days).current(LocalDate.of(2026, 12, 3)))
    }

    @Test fun dstWeekendDoesNotBreakTheStreak() {
        val days = LocalDate.of(2026, 3, 27).daysUntil(LocalDate.of(2026, 3, 31)).toSet()
        assertEquals(5, StreakCalculator(days).current(LocalDate.of(2026, 3, 31)))
        val fall = LocalDate.of(2026, 10, 23).daysUntil(LocalDate.of(2026, 10, 27)).toSet()
        assertEquals(5, StreakCalculator(fall).current(LocalDate.of(2026, 10, 27)))
    }

    @Test fun pendingBreakOneMissedDay() {
        val calc = StreakCalculator(today.minusDays(5).daysUntil(today.minusDays(2)).toSet())
        val brk = calc.pendingBreak(today, emptySet())!!
        assertEquals(today.minusDays(1), brk.firstMissedDay)
        assertEquals(1, brk.missedDays)
        assertEquals(4, brk.before.length)
        assertTrue(brk.repairableByChild)
        assertNull(calc.pendingBreak(today, setOf(today.minusDays(1))))
    }

    @Test fun pendingBreakTwoMissedDaysIsNotChildRepairable() {
        val brk = StreakCalculator(setOf(today.minusDays(3))).pendingBreak(today, emptySet())!!
        assertEquals(2, brk.missedDays)
        assertEquals(false, brk.repairableByChild)
    }

    @Test fun noBreakWhenYesterdayDoneOrNoHistory() {
        assertNull(StreakCalculator(setOf(today.minusDays(1))).pendingBreak(today, emptySet()))
        assertNull(StreakCalculator(emptySet()).pendingBreak(today, emptySet()))
    }

    @Test fun weekStrip() {
        // Mon done, Tue missed, Wed done, Thu (today) empty, Fri/Sat empty, Sun chest.
        val calc = StreakCalculator(setOf(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 2)))
        assertEquals(
            listOf(DayMark.DONE, DayMark.MISSED, DayMark.DONE, DayMark.EMPTY, DayMark.EMPTY, DayMark.EMPTY, DayMark.CHEST),
            calc.weekStrip(today),
        )
        val sunday = LocalDate.of(2026, 12, 6)
        assertEquals(DayMark.DONE, StreakCalculator(setOf(sunday)).weekStrip(sunday).last())
    }

    @Test fun weekStripDoesNotMarkDaysBeforeTheProfileAsMissed() {
        // Profile created on Wednesday (today is Thursday): Mon/Tue are empty, Wed is missed.
        assertEquals(
            listOf(DayMark.EMPTY, DayMark.EMPTY, DayMark.MISSED, DayMark.EMPTY, DayMark.EMPTY, DayMark.EMPTY, DayMark.CHEST),
            StreakCalculator(emptySet()).weekStrip(today, startDate = LocalDate.of(2026, 12, 2)),
        )
    }

    @Test fun currentRunListsDatesOldestFirst() {
        val run = StreakCalculator(today.minusDays(2).daysUntil(today).toSet()).currentRun(today)
        assertEquals(listOf(today.minusDays(2), today.minusDays(1), today), run)
    }
}
