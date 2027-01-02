package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import com.remindo.app.ui.dashboard.automation.hydration_cards.HydrationCardArtwork
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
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
            contentDescription = "Hydration screen with animated original water surface and bottle",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // The artwork already contains the back arrow. Keep its original pixels
        // and connect only the transparent hit area to navigation.
        Box(
            modifier = Modifier
                .offset(x = maxWidth * 0.015f, y = maxHeight * 0.008f)
                .width(maxWidth * 0.14f)
                .height(maxHeight * 0.075f)
                .semantics { contentDescription = "Back" }
                .clickable(onClick = onBack)
        )

        // Transparent hit area over the existing green button.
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
                    .height(maxHeight * 0.31f)
            ) {
                itemsIndexed(records, key = { _, item -> item.id }) { index, item ->
                    val dateTimeLabel = SimpleDateFormat(
                        "hh:mm a, EEEE, MMMM d",
                        Locale.getDefault()
                    ).format(Date(item.startAt ?: Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, item.hour)
                        set(Calendar.MINUTE, item.minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis))
                    HydrationCardArtwork(
                        variant = index % 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clickable { onEditHydrationReminder(item) },
                        quantityText = item.title,
                        dateTimeText = dateTimeLabel
                    )
                }
            }
        }
    }
}

