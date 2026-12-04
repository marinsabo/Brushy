package hr.brushy.app.core.ui.mascot

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
internal fun systemRemovesAnimations(): Boolean =
    Settings.Global.getFloat(LocalContext.current.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

internal enum class MascotGesture { Jump, Cheer, Nod }

private data class MascotFrame(val x: Float = 1f, val y: Float = 1f, val lift: Float = 0f, val tilt: Float = 0f)

private val frameConverter = TwoWayConverter<MascotFrame, AnimationVector4D>(
    { AnimationVector4D(it.x, it.y, it.lift, it.tilt) },
    { MascotFrame(it.v1, it.v2, it.v3, it.v4) },
)

@Composable
internal fun Modifier.mascotGesture(gesture: MascotGesture?, trigger: Any?, animate: Boolean): Modifier {
    if (!animate || gesture == null) return this
    val rest = MascotFrame()
    val frame = remember(gesture, trigger) { Animatable(rest, frameConverter) }
    LaunchedEffect(frame) {
        frame.animateTo(rest, keyframes {
            if (gesture == MascotGesture.Nod) {
                durationMillis = 620
                MascotFrame(y = 0.96f, tilt = -8f) at 160
                MascotFrame(y = 0.94f, tilt = 4f) at 330
            } else {
                val big = gesture == MascotGesture.Cheer
                durationMillis = if (big) 820 else 640
                MascotFrame(x = 1.10f, y = 0.86f) at 85
                MascotFrame(x = 0.93f, y = 1.13f, lift = if (big) 22f else 13f) at 245
                MascotFrame(lift = if (big) 18f else 9f, tilt = if (big) 8f else 0f) at 365
                MascotFrame(x = 1.07f, y = 0.91f) at 500
            }
        })
    }
    return graphicsLayer {
        val pose = frame.value
        transformOrigin = TransformOrigin(0.5f, 0.9f)
        scaleX = pose.x
        scaleY = pose.y
        translationY = -pose.lift.dp.toPx()
        rotationZ = pose.tilt
    }
}
