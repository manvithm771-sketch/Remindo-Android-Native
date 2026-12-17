package com.remindo.app.application.navigation.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.application.di.RemindoAppContainer
import com.remindo.app.application.navigation.RemindoAppShell

@Preview(showBackground = true, name = "Remindo native app shell")
@Composable
private fun RemindoAppShellPreview() {
    RemindoAppShell(appContainer = RemindoAppContainer(LocalContext.current))
}
