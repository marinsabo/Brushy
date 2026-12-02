package hr.brushy.app.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import hr.brushy.app.domain.parent.ParentSettingsProxy

/**
 * While shown: no screenshots, screen recording or recents thumbnail (FLAG_SECURE), and on
 * Android 12+ other apps' overlays are hidden (no tapjacking). For the PIN screens and the
 * parent area. Reference-counted, so overlapping screens during a transition keep it on.
 */
@Composable
fun SecureWindow() {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity) {
        if (secureScreens++ == 0) setSecure(activity, true)
        onDispose { if (--secureScreens == 0) setSecure(activity, false) }
    }
}

/**
 * A parent-only screen: shown only while the PIN session is open. Re-checked on every resume, so
 * after the app was in the background (session ended) or restored after process death the user
 * is sent to the PIN gate instead of seeing the screen.
 */
@Composable
fun ParentOnly(proxy: ParentSettingsProxy, navController: NavHostController, content: @Composable () -> Unit) {
    SecureWindow()
    var allowed by remember { mutableStateOf(proxy.isAuthorized) }
    LifecycleResumeEffect(proxy) {
        allowed = proxy.isAuthorized
        if (!allowed) navController.navigate(Route.ParentPinGate) { popUpTo(Route.Dashboard) }
        onPauseOrDispose { }
    }
    if (allowed) content()
}

private var secureScreens = 0

private fun setSecure(activity: Activity, on: Boolean) {
    val window = activity.window
    if (on) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    // Needs the (normal, install-time) HIDE_OVERLAY_WINDOWS permission; never let it break the screen.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) runCatching { window.setHideOverlayWindows(on) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
