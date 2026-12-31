package com.remindo.app.ui.dashboard.automation.hydration_cards

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun HydrationCardCarousel(
    modifier: Modifier = Modifier,
    cardHeight: androidx.compose.ui.unit.Dp = 210.dp
) {
    var selectedCard by remember { mutableIntStateOf(0) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .pointerInput(selectedCard) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> drag += amount },
                    onDragEnd = {
                        if (abs(drag) > 48.dp.toPx()) {
                            selectedCard = if (drag < 0f) (selectedCard + 1) % 4 else (selectedCard + 3) % 4
                        }
                        drag = 0f
                    },
                    onDragCancel = { drag = 0f }
                )
            }
            .semantics { contentDescription = "Hydration design ${selectedCard + 1} of 4. Swipe left or right to change." },
        contentAlignment = Alignment.Center
    ) {
        when (selectedCard) {
            0 -> HydrationCardOne(Modifier.fillMaxWidth().height(cardHeight))
            1 -> HydrationCardTwo(Modifier.fillMaxWidth().height(cardHeight))
            2 -> HydrationCardThree(Modifier.fillMaxWidth().height(cardHeight))
            else -> HydrationCardFour(Modifier.fillMaxWidth().height(cardHeight))
        }
    }
}
