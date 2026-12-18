# Remindo font resources

Place bundled font files in this Android resource directory.

- Use lowercase resource filenames with underscores, for example: `comic_neue_regular.ttf`.
- Supported formats include `.ttf` and `.otf`.
- Use only font files that Remindo is licensed to bundle and distribute.
- Comic Neue Regular is included under the SIL Open Font License 1.1; its license is stored at `licenses/ComicNeue-OFL.txt`.
- Register bundled families in `common/designsystem/theme/RemindoFonts.kt` with `FontFamily(Font(R.font.resource_name))`.
- Apply the registered family through `RemindoTheme.kt` or a specific text style.
