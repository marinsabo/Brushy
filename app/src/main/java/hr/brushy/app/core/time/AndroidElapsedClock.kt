package hr.brushy.app.core.time

import android.content.Context
import android.provider.Settings
import hr.brushy.app.domain.parent.ElapsedClock

/** Time since boot ([android.os.SystemClock.elapsedRealtime]) and the boot counter, for the PIN lockout. */
class AndroidElapsedClock(private val context: Context) : ElapsedClock {
    override fun elapsedMillis(): Long = android.os.SystemClock.elapsedRealtime()
    override fun bootCount(): Int = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)
}
