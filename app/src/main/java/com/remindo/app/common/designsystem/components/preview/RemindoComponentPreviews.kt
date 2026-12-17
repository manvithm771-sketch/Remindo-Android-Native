package com.remindo.app.common.designsystem.components.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.remindo.app.common.designsystem.components.RemindoButton
import com.remindo.app.common.designsystem.components.RemindoButtonStyle
import com.remindo.app.common.designsystem.components.RemindoCard
import com.remindo.app.common.designsystem.components.RemindoEmptyState
import com.remindo.app.common.designsystem.components.RemindoLoadingState
import com.remindo.app.common.designsystem.components.RemindoTextField
import com.remindo.app.common.designsystem.components.RemindoTopAppBar
import com.remindo.app.common.designsystem.theme.RemindoTheme
import com.remindo.app.common.designsystem.tokens.RemindoSpacing

@Preview(showBackground = true, name = "Remindo design system")
@Composable
private fun RemindoDesignSystemPreview() {
    RemindoTheme {
        Column(
            modifier = Modifier.padding(RemindoSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(RemindoSpacing.Medium)
        ) {
            RemindoTopAppBar(title = "Design system preview")
            RemindoButton(
                label = "Primary action",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            RemindoButton(
                label = "Secondary action",
                onClick = {},
                style = RemindoButtonStyle.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
            RemindoButton(
                label = "Destructive action",
                onClick = {},
                style = RemindoButtonStyle.Destructive,
                modifier = Modifier.fillMaxWidth()
            )
            RemindoCard {
                Text("Reusable content surface")
            }
            RemindoTextField(
                value = "Example reminder",
                onValueChange = {},
                label = "Reminder title",
                placeholder = "Enter a title"
            )
            RemindoEmptyState(
                title = "Nothing here yet",
                description = "New items will appear here."
            )
            RemindoLoadingState(message = "Loading preview")
        }
    }
}
