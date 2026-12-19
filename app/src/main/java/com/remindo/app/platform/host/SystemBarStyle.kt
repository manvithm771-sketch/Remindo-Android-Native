package com.remindo.app.platform.host

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.remindo.app.core.navigation.RemindoDestination

/**
 * Applies the route-specific status-bar colour on the native Compose host.
 * The policy is intentionally limited to the status bar; it does not alter
 * navigation-bar styling, edge-to-edge layout, or Activity ownership.
 */
@Composable
internal fun ApplySystemBarStyle(route: String?) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val style = SystemBarPolicy.forDestination(route)

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        val drawsBehindSystemBars = route == RemindoDestination.SettingsFaq.route ||
            route == RemindoDestination.SettingsPermissions.route
        WindowCompat.setDecorFitsSystemWindows(window, !drawsBehindSystemBars)
        window.statusBarColor = if (drawsBehindSystemBars) android.graphics.Color.TRANSPARENT else style.color
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            style.useDarkIcons
    }
}

@Composable
internal fun ApplyNavigationBarStyle(route: String?) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val style = NavigationBarPolicy.forDestination(route)

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        window.navigationBarColor = style.color
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars =
            style.useDarkIcons
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
