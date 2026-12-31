package com.remindo.app.ui.dashboard.automation.hydration_cards

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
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
    quantityText: String = "250 ml",
    dateTimeText: String = "10:30 AM, Monday, October 24"
) {
    var selectedCard by remember { mutableIntStateOf(0) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1439f / 1536f)
            .pointerInput(selectedCard) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> drag += amount },
                    onDragEnd = {
                        if (abs(drag) > 48.dp.toPx()) {
                            selectedCard = if (drag < 0f) (selectedCard + 1) % 5 else (selectedCard + 4) % 5
                        }
                        drag = 0f
                    },
                    onDragCancel = { drag = 0f }
                )
            }
            .semantics { contentDescription = "Hydration card ${selectedCard + 1} of 5. Swipe left or right to change." },
        contentAlignment = Alignment.Center
    ) {
        when (selectedCard) {
            0 -> HydrationCardOne(Modifier.fillMaxWidth(), quantityText, dateTimeText)
            1 -> HydrationCardTwo(Modifier.fillMaxWidth(), quantityText, dateTimeText)
            2 -> HydrationCardThree(Modifier.fillMaxWidth(), quantityText, dateTimeText)
            3 -> HydrationCardFour(Modifier.fillMaxWidth(), quantityText, dateTimeText)
            else -> HydrationCardFive(Modifier.fillMaxWidth(), quantityText, dateTimeText)
        }
    }
}
