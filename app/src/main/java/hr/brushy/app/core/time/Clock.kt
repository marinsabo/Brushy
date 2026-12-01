package hr.brushy.app.core.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Injectable wall clock. Domain code never calls `Instant.now()` or `ZoneId.systemDefault()` directly. */
interface Clock {
    fun now(): Instant
    fun zone(): ZoneId
}

/** The device clock and its current time zone (re-read on every call, so zone changes apply at once). */
object SystemClock : Clock {
    override fun now(): Instant = Instant.now()
    override fun zone(): ZoneId = ZoneId.systemDefault()
}

/** Today's local date in the clock's current zone. */
fun Clock.today(): LocalDate = DayRules.localDate(now(), zone())
