package com.remindo.app.ui.dashboard.settings.screens.uniquecode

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.parentscare.model.DeviceIdentity

private val UniqueCodePanel = Color(0xFF1E1E20)
private val UniqueCodeBorder = Color(0xFF37373A)
private val UniqueCodeTan = Color(0xFFF4D9B0)

/**
 * Displays this Remindo installation's pairing code.
 *
 * The caller supplies the persisted identity from GetOrCreateDeviceIdentity.
 * The code is an identifier for starting pairing, not an authentication secret.
 */
@Composable
fun UniqueCodeScreen(
    deviceIdentity: DeviceIdentity?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {
        Image(
            painter = painterResource(id = R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Unique Code",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontFamily = RemindoFonts.Sniglet,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(1.dp).weight(0.7f))
            }

            Spacer(Modifier.height(36.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(UniqueCodePanel)
                    .border(1.dp, UniqueCodeBorder, RoundedCornerShape(28.dp))
                    .padding(horizontal = 20.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Your Remindo Code",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontFamily = RemindoFonts.Fredoka,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Share this code with your family member so they can send you a pairing request.",
                    color = Color(0xFFCECED2),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontFamily = RemindoFonts.Sniglet,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF111113))
                        .border(1.dp, UniqueCodeBorder, RoundedCornerShape(18.dp))
                        .padding(vertical = 20.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = deviceIdentity?.pairingCode ?: "-------",
                        color = UniqueCodeTan,
                        fontSize = 31.sp,
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = RemindoFonts.Fredoka,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(18.dp))
                androidx.compose.material3.Button(
                    onClick = {
                        val code = deviceIdentity?.pairingCode
                        if (!code.isNullOrBlank()) {
                            clipboard.setText(AnnotatedString(code))
                            Toast.makeText(context, "Code copied", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !deviceIdentity?.pairingCode.isNullOrBlank(),
                    shape = RoundedCornerShape(15.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = UniqueCodeTan,
                        contentColor = Color(0xFF382315)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null
                    )
                    Text(
                        text = "Copy Code",
                        modifier = Modifier.padding(start = 8.dp),
                        fontSize = 16.sp,
                        fontFamily = RemindoFonts.Fredoka
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Only share this code with someone you trust. Pairing must still be approved on the receiving device.",
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                fontFamily = RemindoFonts.Sniglet,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}
