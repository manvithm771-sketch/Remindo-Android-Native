package com.remindo.app.common.designsystem.theme

import com.remindo.app.R
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * Central registry for app-wide font families.
 *
 * Keep font definitions here so screens can share the same typography.
 */
object RemindoFonts {
    /** Comic Neue regular: a Comic Sans-inspired family used by Automation helper copy. */
    val ComicNeue = FontFamily(Font(R.font.comic_neue_regular))

    /** Sniglet regular: rounded, playful display family. */
    val Sniglet = FontFamily(Font(R.font.sniglet_regular))

    /** Fredoka variable font: rounded display family. */
    val Fredoka = FontFamily(Font(R.font.fredoka))

    /** Baloo 2 variable font: playful typeface for To-do brush-card titles. */
    val Baloo2 = FontFamily(Font(R.font.baloo2, weight = androidx.compose.ui.text.font.FontWeight.Bold))

    /** Outfit variable font: geometric numerals for the reminder date/time controls. */
    val Outfit = FontFamily(Font(R.font.outfit, weight = FontWeight.Normal))

    /** Current app-wide default. Keeps the existing appearance unchanged. */
    val App = FontFamily.Default

    /** Platform-provided families available as optional design choices. */
    val SansSerif = FontFamily.SansSerif
    val Serif = FontFamily.Serif
    val Monospace = FontFamily.Monospace
}
