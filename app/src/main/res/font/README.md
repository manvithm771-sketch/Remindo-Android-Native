# Remindo font resources

Place bundled font files in this Android resource directory.

- Use lowercase resource filenames with underscores, for example: `comic_sans_ms.ttf`.
- Supported formats include `.ttf` and `.otf`.
- Use only font files that Remindo is licensed to bundle and distribute.
- After adding a font file, register it in
  `common/designsystem/theme/RemindoFonts.kt` with
  `FontFamily(Font(R.font.resource_name))`.
- Apply the registered family through `RemindoTheme.kt` or a specific text style.

No font binary is included yet. Comic Sans MS is proprietary; add a properly licensed
font file before registering it. A family name alone does not make that font available
on every Android device.
