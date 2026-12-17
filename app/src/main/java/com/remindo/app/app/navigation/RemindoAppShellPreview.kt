package com.remindo.app.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.app.navigation.RemindoAppShell

@Preview(showBackground = true, name = "Remindo native app shell")
@Composable
private fun RemindoAppShellPreview() {
    RemindoAppShell(appContainer = RemindoAppContainer(LocalContext.current))
}
