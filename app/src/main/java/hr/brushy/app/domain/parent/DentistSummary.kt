package hr.brushy.app.domain.parent

import hr.brushy.app.core.time.Slot
import hr.brushy.app.domain.model.BrushingRecord
import kotlin.math.roundToInt

data class DentistSummary(
    val morning: Int,
    val evening: Int,
    val averageSeconds: Int?,
    val interrupted: Int,
) {
    val total get() = morning + evening

    companion object {
        const val DAYS = 28L

        fun from(records: List<BrushingRecord>): DentistSummary {
            val (completed, interrupted) = records.partition { it.completed }
            return DentistSummary(
                morning = completed.count { it.slot == Slot.MORNING },
                evening = completed.count { it.slot == Slot.EVENING },
                averageSeconds = completed.takeIf { it.isNotEmpty() }?.map { it.durationSec }?.average()?.roundToInt(),
                interrupted = interrupted.size,
            )
        }
    }
}
