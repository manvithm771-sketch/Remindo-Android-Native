package com.remindo.app.ui.dashboard.settings.screens.unique_code

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val CodePanel = Color(0xFF1E1E20)
private val CodeBorder = Color(0xFF37373A)
private val CodeTan = Color(0xFFF4D9B0)
private val CodeMuted = Color(0xFFB5B5BA)

/**
 * Parents Care unique-code page.
 *
 * The code is intentionally not fabricated locally. A real value must be
 * supplied after the authenticated user's code has been securely reserved
 * in Firestore.
 */
@Composable
fun UniqueCodeScreen(
    uniqueCode: String? = null,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {
        Image(
            painter = painterResource(id = R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, top = 18.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹",
                    color = Color.White,
                    fontSize = 38.sp,
                    lineHeight = 40.sp,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(onClick = onBack),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Unique Code",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontFamily = RemindoFonts.Fredoka,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(CodePanel)
                        .border(1.dp, CodeBorder, RoundedCornerShape(28.dp))
                        .padding(horizontal = 20.dp, vertical = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "YOUR PARENTS CARE CODE",
                        color = CodeTan,
                        fontSize = 15.sp,
                        fontFamily = RemindoFonts.Fredoka,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(22.dp))

                    Text(
                        text = uniqueCode ?: "R • • • • • •",
                        color = Color.White,
                        fontSize = 30.sp,
                        letterSpacing = 3.sp,
                        fontFamily = RemindoFonts.Fredoka,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = if (uniqueCode.isNullOrBlank()) {
                            "Your code will appear here after it is securely generated and saved to your Remindo account."
                        } else {
                            "Share this code with the other Remindo device to request pairing."
                        },
                        color = CodeMuted,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontFamily = RemindoFonts.Sniglet,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
