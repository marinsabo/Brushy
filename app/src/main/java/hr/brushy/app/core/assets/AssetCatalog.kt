package hr.brushy.app.core.assets

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import hr.brushy.app.R
import hr.brushy.app.domain.mascot.LayerPosition
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood
import java.util.concurrent.ConcurrentHashMap

/** Logical icon keys used by Foundation components. Content JSON uses its own keys (e.g. `apple`). */
object AssetKeys {
    const val STREAK = "lightning"
    const val ZUBICI = "tooth_sparkle"
    const val CHEST = "treasure"
    const val NAV_HOME = "nav_home"
    const val NAV_LAB = "nav_lab"
    const val NAV_QUIZ = "nav_quiz"
    const val NAV_TIMER = "nav_toothbrush"
    const val NAV_SHOP = "nav_shop"
    const val NAV_BRUSHY = "nav_brushy"
    const val NAV_PARENT = "nav_lock"
    const val CLOSE = "close"
    const val BACK = "back"
    const val CHECK = "check"
    const val BACKSPACE = "backspace"
    const val USER = "user"
    const val CALENDAR = "calendar"
    const val CUTLERY = "cutlery"
    const val MAGNIFIER = "u1f50d"
    const val PAUSE = "pause"
    const val PLAY = "play"
    const val ANALYTICS = "donut_chart"
    const val SETTINGS = "settings"
    const val SHIELD = "shield"
    const val BULB = "light_bulb"
    const val TOOTH = "tooth"
}

/**
 * The one place that maps logical asset keys to drawables (ARCHITECTURE §4–5). Resources are
 * resolved by name at runtime and cached, so new art dropped into `res/drawable-nodpi` with the
 * agreed name is picked up without code changes:
 *
 * - [icon]`(key)` → `ic_<key>`, else the temporary `fallback_<key>` vector, else `fallback_unknown`.
 * - mascot art → `mascot_level_<n>`, `mascot_golden`, `mascot_<pose>`, `mascot_avatar_level_<n>`, `mascot_avatar_golden`.
 * - store items → `item_<itemId>` (card), `layer_<itemId>` / `layer_<itemId>_back` (worn).
 *
 * Never crashes on unknown keys. Swapping placeholder art is a one-file change here.
 */
class AssetCatalog(private val resources: Resources, private val packageName: String) {
    private val cache = ConcurrentHashMap<String, Int>()

    /** 0 if no drawable with that name exists. */
    @SuppressLint("DiscouragedApi") // Name lookup is the point: art arrives independently of code.
    @DrawableRes
    fun drawableOrZero(name: String): Int = cache.getOrPut(name) { resources.getIdentifier(name, "drawable", packageName) }

    @DrawableRes
    fun icon(key: String): Int = drawableOrZero("ic_$key").orElse { drawableOrZero("fallback_$key") }.orElse { R.drawable.fallback_unknown }

    fun hasIcon(key: String): Boolean = drawableOrZero("ic_$key") != 0

    @DrawableRes
    fun mascotLevel(level: Int): Int = mascot("mascot_level_${level.coerceIn(1, 8)}")

    @DrawableRes
    fun mascotGolden(): Int = mascot("mascot_golden").orElse { mascotLevel(8) }

    @DrawableRes
    fun mascot(form: MascotForm): Int = when (form) {
        is MascotForm.Level -> mascotLevel(form.level)
        MascotForm.Golden -> mascotGolden()
    }

    /** Pose art for an emotional state (MascotMoodResolver decides which). */
    @DrawableRes
    fun mascot(mood: MascotMood): Int = mascot(
        when (mood) {
            MascotMood.HAPPY -> "mascot_standing"
            MascotMood.SAD -> "mascot_sad"
            MascotMood.EXCITED -> "mascot_celebrating"
            MascotMood.ENCOURAGING -> "mascot_winking"
            MascotMood.DOCTOR -> "mascot_doctor"
        },
    )

    @DrawableRes
    fun mascotDoctor(thumbsUp: Boolean): Int = if (thumbsUp) drawableOrZero("mascot_doctor_thumbs").orElse { mascot(MascotMood.DOCTOR) } else mascot(MascotMood.DOCTOR)

    /** Laboratorij: worried doctor for a bad Zubi Score / unknown food; falls back to the plain doctor. */
    @DrawableRes
    fun mascotDoctorWorried(): Int = drawableOrZero("mascot_doctor_worried").orElse { mascot(MascotMood.DOCTOR) }

    @DrawableRes
    fun mascotParent(): Int = mascot("mascot_parent")

    /** Head-and-shoulders crop for the dashboard avatar (level 1's is cut from the standing pose); falls back to the full form. */
    @DrawableRes
    fun mascotAvatar(form: MascotForm): Int {
        val name = when (form) {
            is MascotForm.Level -> "mascot_avatar_level_${form.level}"
            MascotForm.Golden -> "mascot_avatar_golden"
        }
        return drawableOrZero(name).orElse { mascot(form) }
    }

    /** Store card art. */
    @DrawableRes
    fun item(itemId: String): Int = drawableOrZero("item_$itemId").orElse { R.drawable.fallback_unknown }

    /** Worn layer art, or null when the item has no art for that position (drawn as an empty layer). */
    @DrawableRes
    fun layer(itemId: String, position: LayerPosition): Int? =
        drawableOrZero(if (position == LayerPosition.EFFECT_BACK) "layer_${itemId}_back" else "layer_$itemId").takeIf { it != 0 }

    /** Timer teeth art, e.g. `teeth("clean")`, `teeth("dirt_q1")`. */
    @DrawableRes
    fun teeth(name: String): Int = drawableOrZero("teeth_$name").orElse { R.drawable.fallback_unknown }

    private fun mascot(name: String): Int = drawableOrZero(name).orElse { R.drawable.fallback_mascot }

    private inline fun Int.orElse(other: () -> Int): Int = if (this != 0) this else other()

    companion object {
        @Volatile private var instance: AssetCatalog? = null

        fun get(context: Context): AssetCatalog = instance ?: synchronized(this) {
            instance ?: AssetCatalog(context.applicationContext.resources, context.packageName).also { instance = it }
        }
    }
}

/** The catalog for the current context (works in previews and screenshot tests too). */
@Composable
fun rememberAssetCatalog(): AssetCatalog {
    val context = LocalContext.current
    return remember(context) { AssetCatalog.get(context) }
}
