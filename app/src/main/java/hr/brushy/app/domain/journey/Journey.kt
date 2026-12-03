package hr.brushy.app.domain.journey

/**
 * One stop of Brushy's trip across Croatia (PRODUCT_SPEC §9a). [day] is the brushed-day count that
 * reaches it. Art is `journey_<id>` when bundled, otherwise a drawn scene or a placeholder.
 * Names and postcard lines are UI copy.
 */
data class JourneyStop(val id: String, val day: Int, val name: String, val postcard: String)

/** "Put od 66 dana": the second act, the diploma and maintenance mode (PRODUCT_SPEC §9a). */
object Journey {
    /** Brushed days (days with at least one completed brushing, in total) for the diploma. */
    const val DIPLOMA_DAYS = 66

    /** About week 4, when novelty drops: the trip starts here. */
    const val START_DAYS = 28

    val stops: List<JourneyStop> = listOf(
        JourneyStop("vukovar", START_DAYS, "Vukovar", "Pozdrav iz Vukovara! Brushy je vidio Dunav i vodotoranj."),
        JourneyStop("zagreb", 39, "Zagreb", "Pozdrav iz Zagreba! Brushy je brojao crvene krovove."),
        JourneyStop("plitvice", 50, "Plitvička jezera", "Pozdrav s Plitvica! Brushy je slušao slapove."),
        JourneyStop("pula", 61, "Pula", "Pozdrav iz Pule! Brushy je obišao Arenu."),
        JourneyStop("split", 72, "Split", "Pozdrav iz Splita! Brushy je šetao rivom."),
        JourneyStop("dubrovnik", 83, "Dubrovnik", "Pozdrav iz Dubrovnika! Brushy je hodao po zidinama."),
    )

    fun progress(brushedDays: Int) = JourneyProgress(brushedDays.coerceAtLeast(0))
}

/** Where the trip is after [brushedDays]. Missed days never move Brushy back. */
data class JourneyProgress(val brushedDays: Int) {
    val started: Boolean get() = brushedDays >= Journey.START_DAYS
    val reached: List<JourneyStop> get() = Journey.stops.filter { brushedDays >= it.day }
    val next: JourneyStop? get() = Journey.stops.firstOrNull { brushedDays < it.day }
    val daysToNext: Int? get() = next?.let { it.day - brushedDays }
    val diplomaEarned: Boolean get() = brushedDays >= Journey.DIPLOMA_DAYS
    val daysToDiploma: Int get() = (Journey.DIPLOMA_DAYS - brushedDays).coerceAtLeast(0)

    /** The stop reached exactly on the [brushedDays]-th brushed day, for BRAVO's note. */
    val arrivedToday: JourneyStop? get() = Journey.stops.firstOrNull { it.day == brushedDays }
}
