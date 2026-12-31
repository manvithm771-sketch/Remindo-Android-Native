package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.theme.RemindoFonts
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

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

        // Animate only the water surface inside the bottom water area. The
        // supplied artwork remains untouched underneath this translucent overlay.
        val waterMotion = rememberInfiniteTransition(label = "hydration-water-wave")
        val wavePhase by waterMotion.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "hydration-water-wave-phase"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val amplitude = 11.dp.toPx()
            val wavelength = size.width * 0.82f
            val startY = size.height * 0.755f

            fun makeWave(baseY: Float, waveAmplitude: Float, phase: Float): Path {
                val path = Path()
                var x = 0f
                path.moveTo(
                    0f,
                    baseY + sin(phase.toDouble()).toFloat() * waveAmplitude
                )
                while (x <= size.width) {
                    val angle = (x / wavelength) * (2f * PI.toFloat()) + phase
                    val y = baseY + sin(angle.toDouble()).toFloat() * waveAmplitude
                    path.lineTo(x, y)
                    x += 3.dp.toPx()
                }
                return path
            }

            // A soft moving highlight and a second slower-looking ripple make
            // the motion readable without repainting the bottle or upper splash.
            drawPath(
                path = makeWave(startY, amplitude, wavePhase),
                color = Color(0xB8E9FFFF),
                style = Stroke(width = 2.2.dp.toPx())
            )
            drawPath(
                path = makeWave(
                    startY + 25.dp.toPx(),
                    amplitude * 0.52f,
                    -wavePhase * 0.72f + 1.1f
                ),
                color = Color(0x5587DDF2),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .background(
                                color = Color(0xFFF9E8C9).copy(alpha = 0.96f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onEditHydrationReminder(item) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = item.title,
                                color = Color(0xFF302216),
                                fontFamily = RemindoFonts.Sniglet,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Every day · $timeLabel",
                                color = Color(0xFF65513B),
                                fontFamily = RemindoFonts.Sniglet
                            )
                        }
                        Text(
                            text = if (item.enabled) "Active" else "Paused",
                            color = if (item.enabled) Color(0xFF26733D) else Color(0xFF8A5B35),
                            fontFamily = RemindoFonts.Sniglet,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
