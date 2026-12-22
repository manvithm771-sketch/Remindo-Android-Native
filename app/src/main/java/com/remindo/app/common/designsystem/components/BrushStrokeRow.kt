package com.remindo.app.common.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val BrushRowInk = Color(0xFF23211E)

private val BrushResources = intArrayOf(
    R.drawable.brush_2, // Coral
    R.drawable.brush_3, // Dusty blue
    R.drawable.brush_1, // Golden yellow
    R.drawable.brush_4, // Sage green
    R.drawable.brush_5, // Golden yellow
    R.drawable.brush_6, // Coral
    R.drawable.brush_7, // Dusty blue
)

private val CircleResources = intArrayOf(
    R.drawable.circle_1,
    R.drawable.circle_2,
    R.drawable.circle_3,
    R.drawable.circle_4,
    R.drawable.circle_5,
    R.drawable.circle_6,
    R.drawable.circle_7,
    R.drawable.circle_8
)

/** Jetpack Compose version of React Native BrushStrokeRow using the original PNG assets. */
@Composable
fun BrushStrokeRow(
    index: Int,
    title: String,
    subtitle: String? = null,
    showSerialNumber: Boolean = true,
    topRightLabel: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    titleFontFamily: FontFamily = RemindoFonts.Sniglet
) {
    val assetIndex = ((index % BrushResources.size) + BrushResources.size) % BrushResources.size

    Row(
        modifier = (if (onClick != null) modifier.clickable(onClick = onClick) else modifier)
            .fillMaxWidth()
            .heightIn(min = 76.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showSerialNumber) {
            if (index in 0..7) {
                Image(
                    painter = painterResource(CircleResources[index]),
                    contentDescription = (index + 1).toString(),
                    modifier = Modifier.size(30.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, BrushRowInk)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (index + 1).toString(),
                            color = BrushRowInk,
                            fontFamily = RemindoFonts.Sniglet,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
        }

        Box(
            modifier = Modifier.weight(1f).heightIn(min = 68.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Image(
                painter = painterResource(BrushResources[assetIndex]),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    color = BrushRowInk,
                    fontFamily = titleFontFamily,
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = BrushRowInk.copy(alpha = 0.85f),
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!topRightLabel.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp),
                    color = Color(0xFFF7E7C9),
                    shape = CircleShape
                ) {
                    Text(
                        text = topRightLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = Color(0xFF6A4A2A),
                        fontSize = 11.sp,
                        fontFamily = RemindoFonts.Sniglet,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        trailingContent?.invoke()
    }
}
