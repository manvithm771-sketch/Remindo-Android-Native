package com.remindo.app.platform.host

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.remindo.app.ui.navigation.RemindoAppShell
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.app.RemindoApplication
import com.remindo.app.platform.lifecycle.RemindoHostLifecycle
import com.remindo.app.platform.location.CityLocationPermissionController
import com.remindo.app.platform.location.CityLocationPermissionHost
import com.remindo.app.platform.notification.NativeNotificationRoute
import com.remindo.app.platform.permission.NativeOnboardingPermissionController
import com.remindo.app.platform.permission.NativeOnboardingPermissionHost

/**
 * Production Compose application host.
 *
 * This is the release and debug launcher. The legacy MainActivity remains
 * temporarily compiled for bridge-retirement work, but it is no longer an
 * exported launcher and is not used for visible app navigation.
 *
 * Window ownership is split deliberately: this Activity configures only the
 * navigation bar; the active Compose destination owns status-bar colour and
 * status-icon contrast through ApplyNativeSystemBarStyle.
 */
open class ComposeHostActivity :
    ComponentActivity(),
    CityLocationPermissionHost,
    NativeOnboardingPermissionHost {

    private val cityLocationPermissionController by lazy {
        CityLocationPermissionController(this)
    }

    private val onboardingPermissionController by lazy {
        NativeOnboardingPermissionController(this)
    }

    override fun readPermissionStatus() = onboardingPermissionController.readStatus()

    override fun requestNotifications() = onboardingPermissionController.requestNotifications()

    override fun requestPhoneState() = onboardingPermissionController.requestPhoneState()

    override fun openExactAlarmSettings() = onboardingPermissionController.openExactAlarmSettings()

    override fun openCallingAccountSettings() = onboardingPermissionController.openCallingAccountSettings()

    override fun openOverlaySettings() = onboardingPermissionController.openOverlaySettings()

    override fun openUsageAccessSettings() = onboardingPermissionController.openUsageAccessSettings()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RemindoHostLifecycle.initialize(this)

        window.navigationBarColor = Color.rgb(250, 223, 182)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true

        val startDestination = NativeNotificationRoute.destinationFrom(intent)
            ?: RemindoDestination.OnboardingGate.route

        setContent {
            RemindoAppShell(
                appContainer = (application as RemindoApplication).appContainer,
                startDestination = startDestination
            )
        }
    }

    override fun requestCityLocation(
        onCityDetected: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        cityLocationPermissionController.requestCityLocation(onCityDetected, onError)
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        cityLocationPermissionController.onRequestPermissionsResult(requestCode, grantResults)
    }

    override fun onResume() {
        super.onResume()
        RemindoHostLifecycle.onHostResumed(this)
    }
}
