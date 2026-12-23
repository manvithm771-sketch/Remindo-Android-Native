package com.remindo.app.platform.host

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.theme.RemindoTheme
import kotlinx.coroutines.delay

/**
 * Short cold-start brand intro. The logo is the same drawable used as the
 * installed app icon; it is not a separately recreated mark.
 */
@Composable
fun RemindoBrandIntro(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val logoShift = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineShift = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        delay(650)
        kotlinx.coroutines.coroutineScope {
            launch {
                logoShift.animateTo(
                    targetValue = -88f,
                    animationSpec = tween(650, easing = FastOutSlowInEasing)
                )
            }
            launch {
                taglineAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                )
            }
            launch {
                taglineShift.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(650, easing = FastOutSlowInEasing)
                )
            }
        }
        delay(950)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RemindoIntroBackground),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.remindo_app_icon),
            contentDescription = "Remindo reminder logo",
            modifier = Modifier
                .size(104.dp)
                .graphicsLayer {
                    translationX = logoShift.value * density
                }
        )

        Text(
            text = "Never miss what matters.",
            color = RemindoIntroInk,
            fontFamily = RemindoFonts.Sniglet,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .offset(x = 76.dp)
                .alpha(taglineAlpha.value)
                .graphicsLayer {
                    translationX = taglineShift.value * density
                }
        )
    }
}

private val RemindoIntroBackground = androidx.compose.ui.graphics.Color(0xFFFADFB6)
private val RemindoIntroInk = androidx.compose.ui.graphics.Color(0xFF382315)
