package com.remindo.app.features.automation.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.parentscare.model.DeviceIdentity

private val ParentsCarePaper = Color(0xFFF8E7CB)
private val ParentsCareInk = Color(0xFF49372B)
private val ParentsCareAccent = Color(0xFFE58B35)

/**
 * Initial Parents Care UI. Pairing is deliberately not simulated: a code entry
 * does not connect devices until an authenticated local transport is implemented.
 */
@Composable
internal fun ParentsCareScreen(
    deviceIdentity: DeviceIdentity?,
    profileName: String,
    onReloadCode: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var enteredCode by remember { mutableStateOf("") }
    var lookupMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxSize().background(ParentsCarePaper)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Text("<", color = ParentsCareInk, fontSize = 27.sp, fontFamily = RemindoFonts.Sniglet)
            }
            Text(
                "Parents Care",
                color = ParentsCareInk,
                fontSize = 25.sp,
                fontFamily = RemindoFonts.Fredoka,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            "Connect family devices to create reminders for one another.",
            color = ParentsCareInk,
            fontSize = 14.sp,
            fontFamily = RemindoFonts.Sniglet
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("YOUR UNIQUE CODE", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka, fontSize = 14.sp)
                if (deviceIdentity == null) {
                    CircularProgressIndicator(color = ParentsCareAccent)
                } else {
                    Text(
                        deviceIdentity.pairingCode,
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Fredoka,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp
                    )
                    Text(
                        profileName.ifBlank { "Profile name not set" },
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 15.sp
                    )
                    Button(
                        onClick = { clipboard.setText(AnnotatedString(deviceIdentity.pairingCode)) },
                        colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                    ) {
                        Text("Copy Code", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                    }
                    Button(
                        onClick = {
                            lookupMessage = null
                            onReloadCode()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ParentsCareInk)
                    ) {
                        Text("Reload Code", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                    }
                }
                Text(
                    "Share this code only with the family member you want to connect.",
                    color = ParentsCareInk.copy(alpha = 0.78f),
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 12.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("PAIR WITH FAMILY", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka, fontSize = 15.sp)
                OutlinedTextField(
                    value = enteredCode,
                    onValueChange = { value ->
                        enteredCode = value.uppercase().filter { it.isLetterOrDigit() }.take(7)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Enter their 7-character code", fontFamily = RemindoFonts.Sniglet) },
                    placeholder = { Text("Example: A2BC3D4", fontFamily = RemindoFonts.Sniglet) }
                )
                Button(
                    onClick = {
                        lookupMessage = when {
                            enteredCode.length != 7 -> "Enter all 7 characters first."
                            enteredCode.equals(deviceIdentity?.pairingCode, ignoreCase = true) ->
                                if (profileName.isBlank()) "This device has no saved profile name yet."
                                else "This code belongs to $profileName."
                            else -> "This code cannot be looked up yet. Cross-device code lookup needs a shared connection or server."
                        }
                    },
                    enabled = enteredCode.length == 7,
                    colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                ) {
                    Text("Find Name", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                }
                lookupMessage?.let { message ->
                    Text(
                        message,
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 13.sp
                    )
                }
                Text(
                    "Name lookup currently works only for this device's own code. Finding another device's profile requires cross-device communication; no fake match is shown.",
                    color = ParentsCareInk.copy(alpha = 0.82f),
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(2.dp))
        Text(
            "Local-first development • No server required",
            modifier = Modifier.fillMaxWidth(),
            color = ParentsCareInk.copy(alpha = 0.7f),
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 12.sp
        )
    }
}
