package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.R
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HydrationScreen(
    viewModel: AutomationViewModel,
    onBack: () -> Unit,
    onAddHydrationReminder: () -> Unit,
    onEditHydrationReminder: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val records = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == "hydration" }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute })
        .orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.hydration_screen),
            contentDescription = "Hydration screen with a water bottle and water splash",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Re-draw only the lower water artwork through a clipped layer. The
        // original image remains underneath, so no artwork, text, or controls
        // are changed; the tiny translation creates a continuous water drift.
        val waterMotion = rememberInfiniteTransition(label = "hydration-water-motion")
        val waterOffsetX by waterMotion.animateFloat(
            initialValue = -1.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hydration-water-x"
        )
        val waterOffsetY by waterMotion.animateFloat(
            initialValue = 0f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hydration-water-y"
        )
        Image(
            painter = painterResource(R.drawable.hydration_screen),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = waterOffsetX * density
                    translationY = waterOffsetY * density
                    clip = true
                    shape = GenericShape { size, _ ->
                        addRect(Rect(0f, size.height * 0.68f, size.width, size.height))
                    }
                },
            contentScale = ContentScale.FillBounds
        )

        // The artwork already contains the back arrow. This transparent hit area
        // connects that pictured control to the existing navigation callback.
        Box(
            modifier = Modifier
                .offset(x = maxWidth * 0.015f, y = maxHeight * 0.008f)
                .width(maxWidth * 0.14f)
                .height(maxHeight * 0.075f)
                .semantics { contentDescription = "Back" }
                .clickable(onClick = onBack)
        )

        // Transparent hit area over the green button in the supplied artwork.
        Box(
            modifier = Modifier
                .offset(x = maxWidth * 0.045f, y = maxHeight * 0.082f)
                .width(maxWidth * 0.91f)
                .height(maxHeight * 0.075f)
                .semantics { contentDescription = "Add Hydration Reminder" }
                .clickable(onClick = onAddHydrationReminder)
        )

        if (records.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .offset(x = maxWidth * 0.07f, y = maxHeight * 0.615f)
                    .width(maxWidth * 0.86f)
                    .height(maxHeight * 0.31f),
            ) {
                itemsIndexed(records, key = { _, item -> item.id }) { index, item ->
                    val timeLabel = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                        Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, item.hour)
                            set(Calendar.MINUTE, item.minute)
                        }.time
                    )
                    BrushStrokeRow(
                        index = index,
                        title = item.title,
                        subtitle = "Every day\\n$timeLabel · ${if (item.enabled) "Active" else "Paused"}",
                        showSerialNumber = false,
                        onClick = { onEditHydrationReminder(item) }
                    )
                }
            }
        }
    }
}
