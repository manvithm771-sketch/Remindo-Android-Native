package com.remindo.app.ui.dashboard.automation.hydration_cards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts

private data class HydrationPalette(
    val bright: Color,
    val middle: Color,
    val deep: Color,
    val glow: Color,
    val glass: Color
)

// Values sampled and tuned against the five approved reference backgrounds.
private val hydrationPalettes = listOf(
    // Lime: olive top, luminous yellow-green left/bottom, deep forest right.
    HydrationPalette(Color(0xFF7BA90B), Color(0xFF416A02), Color(0xFF183A00), Color(0xFFB4D91A), Color(0xFFDDE9A8)),
    // Violet: saturated purple light falling into almost-black plum.
    HydrationPalette(Color(0xFF7C20A5), Color(0xFF3B075E), Color(0xFF19002F), Color(0xFF8C25B9), Color(0xFFE4D6F5)),
    // Orange: hot tangerine illumination against a burnt vermilion field.
    HydrationPalette(Color(0xFFF15A08), Color(0xFFD52B02), Color(0xFF951500), Color(0xFFFF8A13), Color(0xFFFFD5A0)),
    // Emerald: vivid green left glow, dark bottle-green right and upper edge.
    HydrationPalette(Color(0xFF168B43), Color(0xFF07552A), Color(0xFF003017), Color(0xFF31A957), Color(0xFFC8F0D2)),
    // Crimson: luminous coral-red left and lower glow, deep crimson right.
    HydrationPalette(Color(0xFFF0203A), Color(0xFFC90020), Color(0xFF850014), Color(0xFFFF4B58), Color(0xFFFFD4D6))
)

@Composable
fun HydrationCardArtwork(
    variant: Int,
    modifier: Modifier = Modifier,
    quantityText: String = "250 ml",
    dateTimeText: String = "10:30 AM, Monday, October 24"
) {
    val quantityParts = quantityText.trim().ifBlank { "250 ml" }.split(Regex("\\s+"), limit = 2)
    val quantityNumber = quantityParts.firstOrNull().orEmpty()
    val quantityUnit = quantityParts.getOrNull(1).orEmpty()
    val palette = hydrationPalettes[variant.coerceIn(0, hydrationPalettes.lastIndex)]
    Box(
        modifier = modifier
            .aspectRatio(1439f / 1536f)
            .clip(RoundedCornerShape(25.dp))
            .background(
                Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.0f to palette.middle,
                        0.48f to palette.middle,
                        1.0f to palette.deep
                    )
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 1439f
            val sy = size.height / 1536f
            fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)
            fun path(block: Path.() -> Unit) = Path().apply(block)

            // Radial studio lighting: the left side is illuminated while the
            // right side remains deep enough for the cream typography.
            // Reference lighting is deliberately asymmetric: a soft coloured
            // hotspot blooms behind the bottle, while the right text field stays
            // darker and cleaner. A second low hotspot creates the glossy floor.
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.bright.copy(alpha = .94f),
                        palette.bright.copy(alpha = .60f),
                        palette.bright.copy(alpha = .18f),
                        Color.Transparent
                    ),
                    center = pt(275f, 700f),
                    radius = size.width * .62f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glow.copy(alpha = .72f),
                        palette.glow.copy(alpha = .32f),
                        Color.Transparent
                    ),
                    center = pt(485f, 1450f),
                    radius = size.width * .58f
                )
            )
            drawRect(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = .16f),
                        .28f to Color.Transparent,
                        .70f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = .26f)
                    ),
                    start = pt(0f, 0f),
                    end = pt(1439f, 0f)
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = .13f),
                        .22f to Color.Transparent,
                        .78f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = .12f)
                    )
                )
            )

            // Floor reflection beneath the bottle.
            drawOval(
                brush = Brush.radialGradient(
                    listOf(palette.glow.copy(alpha = .58f), palette.glow.copy(alpha = .12f), Color.Transparent),
                    center = pt(285f, 1390f),
                    radius = 270f * sx
                ),
                topLeft = pt(45f, 1300f),
                size = Size(520f * sx, 190f * sy)
            )

            // The bottle silhouette, including its rounded shoulder and base.
            val bottle = path {
                moveTo(pt(188f, 480f).x, pt(188f, 480f).y)
                lineTo(pt(188f, 570f).x, pt(188f, 570f).y)
                cubicTo(pt(188f, 490f).x, pt(188f, 490f).y, pt(145f, 555f).x, pt(145f, 555f).y, pt(145f, 655f).x, pt(145f, 655f).y)
                lineTo(pt(145f, 1260f).x, pt(145f, 1260f).y)
                cubicTo(pt(145f, 1325f).x, pt(145f, 1325f).y, pt(165f, 1352f).x, pt(165f, 1352f).y, pt(235f, 1352f).x, pt(235f, 1352f).y)
                lineTo(pt(370f, 1352f).x, pt(370f, 1352f).y)
                cubicTo(pt(425f, 1352f).x, pt(425f, 1352f).y, pt(438f, 1320f).x, pt(438f, 1320f).y, pt(438f, 1260f).x, pt(438f, 1260f).y)
                lineTo(pt(438f, 655f).x, pt(438f, 655f).y)
                cubicTo(pt(438f, 555f).x, pt(438f, 555f).y, pt(395f, 490f).x, pt(395f, 490f).y, pt(395f, 570f).x, pt(395f, 570f).y)
                lineTo(pt(395f, 480f).x, pt(395f, 480f).y)
                close()
            }
            drawPath(
                bottle,
                Brush.linearGradient(
                    colors = listOf(Color.White.copy(.78f), palette.glass.copy(.26f), Color.White.copy(.42f), palette.deep.copy(.18f)),
                    start = pt(140f, 620f),
                    end = pt(440f, 1180f)
                )
            )
            drawPath(bottle, Color.White.copy(.82f), style = Stroke(width = 4.2f * sx))
            drawPath(bottle, palette.deep.copy(.62f), style = Stroke(width = 2f * sx))

            // Bottle neck and three glass screw rings.
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.White.copy(.76f), palette.glass.copy(.22f), Color.White.copy(.88f), palette.deep.copy(.32f))
                ),
                topLeft = pt(190f, 410f),
                size = Size(208f * sx, 145f * sy),
                cornerRadius = CornerRadius(17f * sx)
            )
            for (i in 0..2) {
                val y = (424f + i * 30f) * sy
                drawLine(Color.White.copy(.9f), Offset(190f * sx, y), Offset(398f * sx, y), 5f * sx)
                drawLine(palette.deep.copy(.7f), Offset(190f * sx, y + 7f * sy), Offset(398f * sx, y + 7f * sy), 2f * sx)
            }
            drawRoundRect(
                color = Color.White.copy(.16f),
                topLeft = pt(166f, 575f),
                size = Size(48f * sx, 690f * sy),
                cornerRadius = CornerRadius(22f * sx)
            )
            drawRoundRect(
                color = Color.White.copy(.48f),
                topLeft = pt(177f, 590f),
                size = Size(13f * sx, 635f * sy),
                cornerRadius = CornerRadius(8f * sx)
            )
            drawRoundRect(
                color = palette.deep.copy(.25f),
                topLeft = pt(410f, 590f),
                size = Size(13f * sx, 650f * sy),
                cornerRadius = CornerRadius(7f * sx)
            )

            // Water line visible inside the glass.
            val innerWater = path {
                moveTo(pt(150f, 820f).x, pt(150f, 820f).y)
                cubicTo(pt(215f, 780f).x, pt(215f, 780f).y, pt(310f, 855f).x, pt(310f, 855f).y, pt(435f, 805f).x, pt(435f, 805f).y)
                lineTo(pt(435f, 1265f).x, pt(435f, 1265f).y)
                cubicTo(pt(435f, 1315f).x, pt(435f, 1315f).y, pt(405f, 1332f).x, pt(405f, 1332f).y, pt(365f, 1332f).x, pt(365f, 1332f).y)
                lineTo(pt(205f, 1332f).x, pt(205f, 1332f).y)
                cubicTo(pt(165f, 1332f).x, pt(165f, 1332f).y, pt(150f, 1300f).x, pt(150f, 1300f).y, pt(150f, 1265f).x, pt(150f, 1265f).y)
                close()
            }
            drawPath(innerWater, Brush.verticalGradient(listOf(Color.White.copy(.14f), palette.glass.copy(.35f), Color.White.copy(.12f))))
            drawPath(innerWater, Color.White.copy(.48f), style = Stroke(width = 2.4f * sx))

            // Pouring stream: layered translucent ribbons create the glassy,
            // folded-water appearance rather than a flat blue shape.
            val pour = path {
                moveTo(pt(755f, -25f).x, pt(755f, -25f).y)
                cubicTo(pt(690f, 115f).x, pt(690f, 115f).y, pt(590f, 235f).x, pt(590f, 235f).y, pt(450f, 310f).x, pt(450f, 310f).y)
                cubicTo(pt(355f, 365f).x, pt(355f, 365f).y, pt(310f, 465f).x, pt(310f, 465f).y, pt(280f, 575f).x, pt(280f, 575f).y)
                cubicTo(pt(255f, 665f).x, pt(255f, 665f).y, pt(315f, 755f).x, pt(315f, 755f).y, pt(385f, 805f).x, pt(385f, 805f).y)
            }
            drawPath(pour, Color.White.copy(.5f), style = Stroke(width = 102f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(pour, Brush.linearGradient(listOf(Color.White.copy(.95f), palette.glass.copy(.55f), Color.White.copy(.72f))), style = Stroke(width = 72f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(pour, Color.White.copy(.88f), style = Stroke(width = 8f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(pour, palette.deep.copy(.24f), style = Stroke(width = 3f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))

            // Side splash behind the bottle, with curling tips.
            val sideSplash = path {
                moveTo(pt(335f, 635f).x, pt(335f, 635f).y)
                cubicTo(pt(470f, 585f).x, pt(470f, 585f).y, pt(520f, 700f).x, pt(520f, 700f).y, pt(430f, 820f).x, pt(430f, 820f).y)
                cubicTo(pt(520f, 875f).x, pt(520f, 875f).y, pt(495f, 980f).x, pt(495f, 980f).y, pt(415f, 1000f).x, pt(415f, 1000f).y)
            }
            drawPath(sideSplash, Color.White.copy(.5f), style = Stroke(width = 48f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(sideSplash, Brush.linearGradient(listOf(Color.White.copy(.92f), palette.glass.copy(.3f), Color.White.copy(.72f))), style = Stroke(width = 29f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(sideSplash, Color.White.copy(.82f), style = Stroke(width = 3f * sx))

            // Crown-like splash around the bottle base.
            val baseSplash = path {
                moveTo(pt(12f, 1035f).x, pt(12f, 1035f).y)
                cubicTo(pt(90f, 1010f).x, pt(90f, 1010f).y, pt(92f, 900f).x, pt(92f, 900f).y, pt(160f, 970f).x, pt(160f, 970f).y)
                cubicTo(pt(215f, 1025f).x, pt(215f, 1025f).y, pt(250f, 1080f).x, pt(250f, 1080f).y, pt(300f, 1040f).x, pt(300f, 1040f).y)
                cubicTo(pt(370f, 985f).x, pt(370f, 985f).y, pt(405f, 920f).x, pt(405f, 920f).y, pt(445f, 990f).x, pt(445f, 990f).y)
                cubicTo(pt(485f, 1080f).x, pt(485f, 1080f).y, pt(415f, 1135f).x, pt(415f, 1135f).y, pt(355f, 1150f).x, pt(355f, 1150f).y)
            }
            drawPath(baseSplash, Color.White.copy(.42f), style = Stroke(width = 78f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(baseSplash, Brush.linearGradient(listOf(Color.White.copy(.9f), palette.glass.copy(.5f), Color.White.copy(.76f))), style = Stroke(width = 52f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(baseSplash, Color.White.copy(.9f), style = Stroke(width = 4f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))

            // Foreground water ribbon spanning the full card width.
            val ribbon = path {
                moveTo(pt(-25f, 1190f).x, pt(-25f, 1190f).y)
                cubicTo(pt(150f, 1160f).x, pt(150f, 1160f).y, pt(260f, 1230f).x, pt(260f, 1230f).y, pt(425f, 1245f).x, pt(425f, 1245f).y)
                cubicTo(pt(650f, 1270f).x, pt(650f, 1270f).y, pt(800f, 1340f).x, pt(800f, 1340f).y, pt(980f, 1290f).x, pt(980f, 1290f).y)
                cubicTo(pt(1150f, 1240f).x, pt(1150f, 1240f).y, pt(1280f, 1270f).x, pt(1280f, 1270f).y, pt(1460f, 1245f).x, pt(1460f, 1245f).y)
            }
            drawPath(ribbon, palette.deep.copy(.5f), style = Stroke(width = 94f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(ribbon, Brush.verticalGradient(listOf(Color.White.copy(.92f), palette.glass.copy(.68f), palette.deep.copy(.28f))), style = Stroke(width = 72f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(ribbon, Color.White.copy(.9f), style = Stroke(width = 5f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(ribbon, Color.White.copy(.34f), style = Stroke(width = 22f * sx, cap = androidx.compose.ui.graphics.StrokeCap.Round))

            // Fine glass highlights and the small suspended droplets.
            val droplets = listOf(
                Triple(390f, 65f, 7f), Triple(635f, 30f, 5f), Triple(170f, 265f, 10f),
                Triple(118f, 390f, 8f), Triple(470f, 365f, 12f), Triple(520f, 520f, 8f),
                Triple(72f, 790f, 9f), Triple(520f, 880f, 8f), Triple(65f, 1110f, 11f),
                Triple(530f, 1160f, 7f), Triple(100f, 1390f, 8f), Triple(610f, 1330f, 6f),
                Triple(1040f, 1270f, 8f), Triple(1330f, 1320f, 6f), Triple(345f, 690f, 6f),
                Triple(245f, 900f, 5f), Triple(300f, 1165f, 6f), Triple(445f, 750f, 5f)
            )
            droplets.forEachIndexed { index, (x, y, radius) ->
                val center = pt(x, y)
                val r = radius * sx
                drawCircle(Color.White.copy(.82f), r, center)
                drawCircle(palette.deep.copy(.42f), r * .72f, center + Offset(r * .12f, r * .16f))
                drawCircle(Color.White.copy(.96f), r * .28f, center - Offset(r * .28f, r * .3f))
            }
            for (i in 0..13) {
                val x = (178f + (i % 4) * 61f) * sx
                val y = (745f + (i / 4) * 120f) * sy
                drawCircle(Color.White.copy(.72f), (3.5f + (i % 3)) * sx, Offset(x, y))
            }
            drawLine(Color.White.copy(.64f), pt(175f, 565f), pt(405f, 565f), 3f * sx)
            drawLine(Color.White.copy(.42f), pt(160f, 1298f), pt(425f, 1298f), 3f * sx)

            // Delicate luminous inner rim and a soft highlight at the card edge.
            drawRoundRect(
                color = Color.White.copy(alpha = .20f),
                topLeft = Offset(1.2f * sx, 1.2f * sy),
                size = Size(size.width - 2.4f * sx, size.height - 2.4f * sy),
                cornerRadius = CornerRadius(34f * sx),
                style = Stroke(width = 2.2f * sx)
            )
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val cream = Color(0xFFFFFBEA)
            Text(
                text = "Stay hydrated",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = maxHeight * .052f, end = maxWidth * .055f)
                    .width(maxWidth * .39f),
                color = cream,
                fontSize = (maxWidth.value * .049f).sp,
                fontFamily = RemindoFonts.Sniglet,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1
            )
            Text(
                text = quantityNumber,
                modifier = Modifier
                    .offset(x = maxWidth * .35f, y = maxHeight * .29f)
                    .width(maxWidth * .25f),
                color = cream,
                fontSize = (maxWidth.value * .15f).sp,
                fontFamily = RemindoFonts.Fredoka,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
                maxLines = 1
            )
            Text(
                text = quantityUnit,
                modifier = Modifier
                    .offset(x = maxWidth * .55f, y = maxHeight * .355f)
                    .width(maxWidth * .16f),
                color = cream,
                fontSize = (maxWidth.value * .052f).sp,
                fontFamily = RemindoFonts.Fredoka,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = "Date & Time",
                modifier = Modifier
                    .offset(x = maxWidth * .35f, y = maxHeight * .455f)
                    .width(maxWidth * .55f),
                color = cream,
                fontSize = (maxWidth.value * .034f).sp,
                fontFamily = RemindoFonts.Sniglet,
                maxLines = 1
            )
            Text(
                text = dateTimeText,
                modifier = Modifier
                    .offset(x = maxWidth * .35f, y = maxHeight * .50f)
                    .width(maxWidth * .60f),
                color = cream,
                fontSize = (maxWidth.value * .033f).sp,
                fontFamily = RemindoFonts.Sniglet,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HydrationCardOne(modifier: Modifier = Modifier, quantityText: String = "250 ml", dateTimeText: String = "10:30 AM, Monday, October 24") = HydrationCardArtwork(0, modifier, quantityText, dateTimeText)

@Composable
fun HydrationCardTwo(modifier: Modifier = Modifier, quantityText: String = "250 ml", dateTimeText: String = "10:30 AM, Monday, October 24") = HydrationCardArtwork(1, modifier, quantityText, dateTimeText)

@Composable
fun HydrationCardThree(modifier: Modifier = Modifier, quantityText: String = "250 ml", dateTimeText: String = "10:30 AM, Monday, October 24") = HydrationCardArtwork(2, modifier, quantityText, dateTimeText)

@Composable
fun HydrationCardFour(modifier: Modifier = Modifier, quantityText: String = "250 ml", dateTimeText: String = "10:30 AM, Monday, October 24") = HydrationCardArtwork(3, modifier, quantityText, dateTimeText)

@Composable
fun HydrationCardFive(modifier: Modifier = Modifier, quantityText: String = "250 ml", dateTimeText: String = "10:30 AM, Monday, October 24") = HydrationCardArtwork(4, modifier, quantityText, dateTimeText)
