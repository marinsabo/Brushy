package hr.brushy.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PermissionsTest {
    @Suppress("DEPRECATION")
    @Test fun appRequestsOnlyAllowedPermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty().toSet()
        val allowed = setOf(
            Manifest.permission.VIBRATE,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.RECEIVE_BOOT_COMPLETED,
            "hr.brushy.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            Manifest.permission.HIDE_OVERLAY_WINDOWS,
        )

        assertFalse("Brushy requests INTERNET", Manifest.permission.INTERNET in requested)
        assertTrue("Brushy requests VIBRATE", Manifest.permission.VIBRATE in requested)
        val unexpected = requested - allowed
        assertTrue("Unexpected permissions: $unexpected", unexpected.isEmpty())
    }
}
