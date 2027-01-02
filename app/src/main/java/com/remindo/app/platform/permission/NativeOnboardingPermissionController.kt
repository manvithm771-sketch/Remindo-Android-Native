package com.remindo.app.platform.permission

import android.Manifest
import android.app.Activity
import android.app.AppOpsManager
import android.app.AlarmManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat
import com.remindo.app.domain.onboarding.model.OnboardingPermissionStatus
import com.remindo.app.platform.accessibility.RemindoAccessibilityService
import com.remindo.app.platform.telecom.account.TelecomAccountCoordinator
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

/**
 * Activity-scoped native owner for onboarding runtime permissions and special
 * access settings. No WebView or JavaScript permission bridge is involved.
 */
internal class NativeOnboardingPermissionController(
    private val activity: Activity
) {
    private val telecom by lazy { activity.getSystemService(TelecomManager::class.java) }
    private val accountHandle by lazy { ReminderTelecomGateway.accountHandle(activity) }
    private val telecomCoordinator by lazy {
        TelecomAccountCoordinator(
            activity = activity,
            telecom = requireNotNull(telecom),
            accountHandle = accountHandle
        )
    }

    fun readStatus(): OnboardingPermissionStatus {
        val notificationsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        val microphoneGranted = ContextCompat.checkSelfPermission(
            activity, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val phoneStateGranted = ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        val exactAlarmsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            activity.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
        // Remindo registers a managed call-provider account. The enabled-account
        // list is protected by READ_PHONE_STATE and reflects the user's setting.
        val overlayEnabled = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(activity)
        val usageAccessEnabled = hasUsageAccess()
        val accessibilityEnabled = isAccessibilityServiceEnabled()
        val callingAccountEnabled = phoneStateGranted && runCatching {
            telecom?.callCapablePhoneAccounts?.contains(accountHandle) == true
        }.getOrDefault(false)

        return OnboardingPermissionStatus(
            notifications = notificationsGranted,
            exactAlarms = exactAlarmsGranted,
            phoneState = phoneStateGranted,
            callingAccount = callingAccountEnabled,
            overlay = overlayEnabled,
            usageAccess = usageAccessEnabled,
            accessibilityService = accessibilityEnabled,
            microphone = microphoneGranted
        )
    }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_NOTIFICATIONS
            )
        }
    }

    fun requestMicrophone() {
        activity.requestPermissions(
            arrayOf(Manifest.permission.RECORD_AUDIO),
            REQUEST_MICROPHONE
        )
    }

    fun requestPhoneState() {
        activity.requestPermissions(
            arrayOf(Manifest.permission.READ_PHONE_STATE),
            REQUEST_PHONE_STATE
        )
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${activity.packageName}")
            )
            activity.startActivity(intent)
        }
    }

    fun openCallingAccountSettings() {
        telecomCoordinator.registerAccount(openSettings = true)
    }

    fun openOverlaySettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(activity)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${activity.packageName}")
            )
            activity.startActivity(intent)
        }
    }

    /** Opens Android's special Usage Access page; the user must enable Remindo manually. */
    fun openUsageAccessSettings() {
        if (!hasUsageAccess()) {
            activity.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
    }

    /** Opens Android Accessibility settings; the user must enable Remindo manually. */
    fun openAccessibilitySettings() {
        if (!isAccessibilityServiceEnabled()) {
            activity.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = ComponentName(activity, RemindoAccessibilityService::class.java)
            .flattenToString()
        val enabledServices = Settings.Secure.getString(
            activity.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = activity.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            activity.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private companion object {
        const val REQUEST_NOTIFICATIONS = 7401
        const val REQUEST_PHONE_STATE = 7402
        const val REQUEST_MICROPHONE = 7403
    }
}
