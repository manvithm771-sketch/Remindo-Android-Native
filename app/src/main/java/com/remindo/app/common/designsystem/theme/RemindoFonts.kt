package com.remindo.app.common.designsystem.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * Central registry for app-wide font families.
 *
 * Keep font definitions here so screens can share the same typography.
 * When a licensed font file is added under res/font, register it here with
 * FontFamily(Font(R.font.font_resource_name)) and use that entry in the theme.
 */
object RemindoFonts {
    /** Current app-wide default. Keeps the existing appearance unchanged. */
    val App = FontFamily.Default

    /** Platform-provided families available as optional design choices. */
    val SansSerif = FontFamily.SansSerif
    val Serif = FontFamily.Serif
    val Monospace = FontFamily.Monospace
}
