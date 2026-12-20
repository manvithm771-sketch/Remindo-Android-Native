package com.remindo.app.features.automation.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Entry point for the Parents Care feature.
 *
 * The pairing flow and reminder transfer will be implemented separately.
 */
@Composable
internal fun ParentsCareScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Parents Care")
    }
}
