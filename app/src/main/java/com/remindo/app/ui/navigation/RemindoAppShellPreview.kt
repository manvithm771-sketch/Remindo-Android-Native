package com.remindo.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.remindo.app.di.RemindoAppContainer

@Preview(showBackground = true, name = "Remindo native app shell")
@Composable
private fun RemindoAppShellPreview() {
    RemindoAppShell(appContainer = RemindoAppContainer(LocalContext.current))
}
