package com.remindo.app.features.automation.presentation.hydration

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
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

    // Deform the actual water pixels in the supplied artwork. This does not draw
    // replacement wave strokes or move the bottle, splash, text, or controls.
    val waterMotion = rememberInfiniteTransition(label = "hydration-water-motion")
    val wavePhase by waterMotion.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing)
        ),
        label = "hydration-water-phase"
    )
    val waterShader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { RuntimeShader(HYDRATION_WATER_SHADER) }
    } else {
        null
    }
    val animatedArtworkModifier = if (waterShader != null) {
        Modifier.graphicsLayer {
            waterShader.setFloatUniform("resolution", size.width, size.height)
            waterShader.setFloatUniform("time", wavePhase)
            renderEffect = RenderEffect
                .createRuntimeShaderEffect(waterShader, "input")
                .asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.hydration_screen),
            contentDescription = "Hydration screen with animated original water surface and bottle",
            modifier = Modifier
                .fillMaxSize()
                .then(animatedArtworkModifier),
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

private const val HYDRATION_WATER_SHADER = """
    uniform shader input;
    uniform float2 resolution;
    uniform float time;

    half4 main(float2 coord) {
        float2 uv = coord / resolution;
        float x = uv.x;

        // This profile follows the crest already present in hydration_screen.png.
        // The shader only displaces sampled artwork pixels around that surface.
        float originalCrest =
            0.742
            + 0.019 * sin(6.2831853 * (x * 2.0 - 0.20))
            + 0.006 * sin(6.2831853 * (x * 5.0 + 0.12));

        float crestDistance = uv.y - originalCrest;
        float crestMask = exp(-abs(crestDistance) * 78.0);
        float travellingRipple =
            sin(x * 17.0 - time * 1.35)
            + 0.38 * sin(x * 29.0 + time * 0.82);

        // A small vertical displacement animates the existing irregular crest.
        float verticalShift = travellingRipple * 5.8 * crestMask;

        // Subtle lateral flow moves the original reflections inside the water.
        // It is restricted below the crest and creates no drawn lines.
        float waterMask = smoothstep(originalCrest + 0.004, originalCrest + 0.055, uv.y);
        float horizontalShift =
            (sin(uv.y * 92.0 - time * 1.1) * 1.8
            + sin(uv.y * 47.0 + time * 0.72) * 0.9) * waterMask;

        return input.eval(coord + float2(horizontalShift, verticalShift));
    }
"""
