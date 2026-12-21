package com.remindo.app.features.automation.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.parentscare.model.DeviceIdentity
import com.remindo.app.features.parentscare.data.ParentsCareCoordinator
import com.remindo.app.features.parentscare.data.PendingFamilyPairing
import com.remindo.app.features.parentscare.data.communication.NearbyConnectionPrompt
import com.remindo.app.features.parentscare.data.communication.NearbyParentsCarePeer
import com.remindo.app.domain.parentscare.model.FamilyMember
import kotlinx.coroutines.flow.MutableStateFlow

private val ParentsCarePaper = Color(0xFFF8E7CB)
private val ParentsCareInk = Color(0xFF49372B)
private val ParentsCareAccent = Color(0xFFE58B35)

@Composable
internal fun ParentsCareScreen(
    deviceIdentity: DeviceIdentity?,
    profileName: String,
    coordinator: ParentsCareCoordinator?,
    onReloadCode: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var enteredCode by remember { mutableStateOf("") }
    var minutesAhead by remember { mutableStateOf("5") }
    var reminderTitle by remember { mutableStateOf("") }
    var selectedRecipient by remember { mutableStateOf("") }
    var lookupMessage by remember { mutableStateOf<String?>(null) }

    val peersFlow = remember(coordinator) { coordinator?.peers ?: MutableStateFlow(emptyList<NearbyParentsCarePeer>()) }
    val promptFlow = remember(coordinator) { coordinator?.connectionPrompt ?: MutableStateFlow<NearbyConnectionPrompt?>(null) }
    val pendingFlow = remember(coordinator) { coordinator?.pendingPairing ?: MutableStateFlow<PendingFamilyPairing?>(null) }
    val foundProfileFlow = remember(coordinator) { coordinator?.foundProfile ?: MutableStateFlow<NearbyParentsCarePeer?>(null) }
    val membersFlow = remember(coordinator) { coordinator?.familyMembers ?: MutableStateFlow(emptyList<FamilyMember>()) }
    val statusFlow = remember(coordinator) { coordinator?.status ?: MutableStateFlow("Pairing is not ready") }

    val peers by peersFlow.collectAsStateWithLifecycle()
    val connectionPrompt by promptFlow.collectAsStateWithLifecycle()
    val pendingPairing by pendingFlow.collectAsStateWithLifecycle()
    val foundProfile by foundProfileFlow.collectAsStateWithLifecycle()
    val familyMembers by membersFlow.collectAsStateWithLifecycle()
    val status by statusFlow.collectAsStateWithLifecycle()

    DisposableEffect(coordinator) {
        onDispose { coordinator?.close() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) {
            coordinator?.startNearby()
        } else {
            lookupMessage = "Nearby permissions are needed to find and connect family devices."
        }
    }

    fun startNearbyWithPermissions() {
        val required = buildList {
            if (Build.VERSION.SDK_INT >= 31) {
                add(Manifest.permission.BLUETOOTH_ADVERTISE)
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (Build.VERSION.SDK_INT >= 33) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            } else if (Build.VERSION.SDK_INT >= 29) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        val missing = required.filter {
            ContextCompat.checkSelfPermission(context, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) coordinator?.startNearby()
        else permissionLauncher.launch(missing.toTypedArray())
    }

    val matchingPeers = peers.filter { it.pairingCode.equals(enteredCode, ignoreCase = true) }
    val matchingPeer = matchingPeers.singleOrNull()

    Column(
        modifier = modifier.fillMaxSize().background(ParentsCarePaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Text("←", color = ParentsCareInk, fontSize = 27.sp, fontFamily = RemindoFonts.Sniglet)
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
            "Connect family devices nearby. A parent must approve every new family connection.",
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
                verticalArrangement = Arrangement.spacedBy(9.dp)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { clipboard.setText(AnnotatedString(deviceIdentity.pairingCode)) },
                            colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                        ) {
                            Text("Copy Code", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                        }
                        Button(
                            onClick = onReloadCode,
                            colors = ButtonDefaults.buttonColors(containerColor = ParentsCareInk)
                        ) {
                            Text("Reload Code", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                        }
                    }
                }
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
                Text("NEARBY CONNECTION", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka, fontSize = 15.sp)
                Text(status, color = ParentsCareInk, fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
                Button(
                    onClick = ::startNearbyWithPermissions,
                    enabled = coordinator != null,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                ) {
                    Text("Find Nearby Remindo Devices", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                }
                Text(
                    "Both phones should keep Remindo open and allow nearby permissions. Nearby pairing works without a Remindo server.",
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
                Text("ENTER FAMILY CODE", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka, fontSize = 15.sp)
                OutlinedTextField(
                    value = enteredCode,
                    onValueChange = { value ->
                        enteredCode = value.uppercase().filter { it.isLetterOrDigit() }.take(7)
                        lookupMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("7-character code", fontFamily = RemindoFonts.Sniglet) },
                    placeholder = { Text("Example: A2BC3D4", fontFamily = RemindoFonts.Sniglet) }
                )
                Button(
                    onClick = {
                        lookupMessage = when {
                            enteredCode.length != 7 -> "Enter all 7 characters."
                            enteredCode.equals(deviceIdentity?.pairingCode, ignoreCase = true) ->
                                "This is your own device: ${profileName.ifBlank { "profile name not set" }}."
                            matchingPeers.size > 1 -> "More than one nearby device has this code. Ask the owners to reload their codes, then try again."
                            matchingPeer != null -> {
                                coordinator?.requestPairing(enteredCode)
                                "Connecting securely. Compare the authentication digits on both phones."
                            }
                            else -> "No nearby device is advertising this code. Ask them to open Parents Care and start discovery."
                        }
                    },
                    enabled = enteredCode.length == 7,
                    colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                ) {
                    Text("Find Name", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                }
                lookupMessage?.let {
                    Text(it, color = ParentsCareInk, fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
                }
                if (matchingPeer != null) {
                    Text(
                        "A nearby device is advertising this code. Its profile name will be shown after the encrypted connection is verified.",
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 12.sp
                    )
                }
            }
        }

        foundProfile?.let { found ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PROFILE FOUND", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka)
                    Text(
                        found.displayName,
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Fredoka,
                        fontSize = 21.sp
                    )
                    Text(
                        "Is this the person you want to connect with?",
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet
                    )
                    Button(
                        onClick = { coordinator?.confirmPairing() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                    ) {
                        Text("Confirm Name & Send Pairing Request", color = Color.White, fontFamily = RemindoFonts.Fredoka)
                    }
                }
            }
        }

        connectionPrompt?.let { prompt ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("VERIFY NEARBY DEVICE", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka)
                    Text("Connecting to ${prompt.remoteName}", color = ParentsCareInk, fontFamily = RemindoFonts.Sniglet)
                    Text(
                        prompt.authenticationDigits,
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Fredoka,
                        fontSize = 28.sp,
                        letterSpacing = 4.sp
                    )
                    Text(
                        "Compare these digits with the other phone. Accept only when both phones show the same digits.",
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { coordinator?.acceptConnection(prompt.endpointId) },
                            colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                        ) { Text("Digits Match", color = Color.White) }
                        Button(
                            onClick = { coordinator?.rejectConnection(prompt.endpointId) },
                            colors = ButtonDefaults.buttonColors(containerColor = ParentsCareInk)
                        ) { Text("Reject", color = Color.White) }
                    }
                }
            }
        }

        pendingPairing?.let { pending ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PARENT APPROVAL REQUIRED", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka)
                    Text(
                        "${pending.request.requesterDisplayName} wants to connect as a child device.",
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet
                    )
                    Text("Pairing code: ${pending.request.requesterPairingCode}", color = ParentsCareInk, fontFamily = RemindoFonts.Sniglet)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { coordinator?.approvePairing() },
                            colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                        ) { Text("Approve", color = Color.White) }
                        Button(
                            onClick = { coordinator?.rejectPairing() },
                            colors = ButtonDefaults.buttonColors(containerColor = ParentsCareInk)
                        ) { Text("Reject", color = Color.White) }
                    }
                }
            }
        }

        if (familyMembers.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CONNECTED FAMILY", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka)
                    familyMembers.forEach { member ->
                        Text(
                            "${member.displayName} • ${member.role.name.lowercase().replaceFirstChar { it.uppercase() }}",
                            color = ParentsCareInk,
                            fontFamily = RemindoFonts.Sniglet
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EC))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CREATE FAMILY REMINDER", color = ParentsCareInk, fontFamily = RemindoFonts.Fredoka)
                    Text(
                        "Choose an approved family member. The receiving phone saves this as a normal Remindo reminder.",
                        color = ParentsCareInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 12.sp
                    )
                    familyMembers.forEach { member ->
                        Button(
                            onClick = { selectedRecipient = member.deviceId },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedRecipient == member.deviceId) ParentsCareAccent else ParentsCareInk
                            )
                        ) {
                            Text(
                                if (selectedRecipient == member.deviceId) "Selected: ${member.displayName}" else member.displayName,
                                color = Color.White,
                                fontFamily = RemindoFonts.Fredoka
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reminderTitle,
                        onValueChange = { reminderTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Reminder title", fontFamily = RemindoFonts.Sniglet) }
                    )
                    OutlinedTextField(
                        value = minutesAhead,
                        onValueChange = { minutesAhead = it.filter { character -> character.isDigit() }.take(4) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Remind in how many minutes?", fontFamily = RemindoFonts.Sniglet) }
                    )
                    Button(
                        onClick = {
                            val minutes = minutesAhead.toLongOrNull() ?: 0L
                            if (selectedRecipient.isNotBlank() && reminderTitle.isNotBlank() && minutes > 0L) {
                                coordinator?.sendReminder(
                                    selectedRecipient,
                                    reminderTitle,
                                    System.currentTimeMillis() + minutes * 60_000L
                                )
                            }
                        },
                        enabled = selectedRecipient.isNotBlank() && reminderTitle.isNotBlank() &&
                            (minutesAhead.toLongOrNull() ?: 0L) > 0L,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ParentsCareAccent)
                    ) {
                        Text("Send Reminder", fontFamily = RemindoFonts.Fredoka, color = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            "Nearby peer-to-peer • No Remindo server or internet required • Keep both phones nearby",
            modifier = Modifier.fillMaxWidth(),
            color = ParentsCareInk.copy(alpha = 0.7f),
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 11.sp
        )
    }
}
