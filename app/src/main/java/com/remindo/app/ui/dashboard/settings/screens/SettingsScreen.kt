package com.remindo.app.features.profile.presentation

import android.widget.Toast
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.RemindoButton
import com.remindo.app.R
import com.remindo.app.common.designsystem.components.RemindoButtonStyle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.settings.model.UserProfile
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val SettingsBlack = Color(0xFF050505)
private val SettingsPanel = Color(0xFF1E1E20)
private val SettingsLine = Color(0xFF37373A)
private val SettingsMuted = Color(0xFFB5B5BA)
private val SettingsTan = Color(0xFFF4D9B0)
private val SettingsBrown = Color(0xFF382315)

/** Settings screen rebuilt from the Settingspage.jpg repository reference. */
@Composable
fun SettingsScreen(
    viewModel: ProfileViewModel,
    onOpenAccountSetup: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenPage: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = (state.profile as? RemindoUiState.Success)?.data
    var showEditProfile by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val savedPhotoUri = remember {
        context.getSharedPreferences("remindo_settings_profile", android.content.Context.MODE_PRIVATE)
            .getString("profile_photo_uri", null)?.let(Uri::parse)
    }
    val displayedPhotoUri = selectedPhotoUri ?: savedPhotoUri
    val profileBitmap by produceState<Bitmap?>(initialValue = null, displayedPhotoUri) {
        value = displayedPhotoUri?.let { uri ->
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream) }
                }.getOrNull()
            }
        }
    }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            selectedPhotoUri = uri
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                ProfileFeatureEvent.ProfileSaved -> {
                    selectedPhotoUri?.let { uri ->
                        context.getSharedPreferences("remindo_settings_profile", android.content.Context.MODE_PRIVATE)
                            .edit().putString("profile_photo_uri", uri.toString()).apply()
                    }
                    selectedPhotoUri = null
                    showEditProfile = false
                    Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                }
                is ProfileFeatureEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SettingsBlack)) {
        Image(
            painter = painterResource(id = R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (showEditProfile) {
            Dialog(
                onDismissRequest = { showEditProfile = false; selectedPhotoUri = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(SettingsPanel)
                        .border(1.dp, SettingsLine, RoundedCornerShape(30.dp))
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Edit Profile",
                            color = Color.White,
                            fontSize = 23.sp,
                            lineHeight = 30.sp,
                            fontFamily = RemindoFonts.Fredoka,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showEditProfile = false; selectedPhotoUri = null },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close edit profile",
                                tint = SettingsMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD0D2D5)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                bitmap = profileBitmap!!.asImageBitmap(),
                                contentDescription = "Selected profile image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Canvas(Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = Color(0xFFF5F5F5),
                                    radius = 23.5.dp.toPx(),
                                    center = Offset(size.width * 0.5f, size.height * 0.36f)
                                )
                                val shoulders = Path().apply {
                                    moveTo(size.width * 0.12f, size.height)
                                    cubicTo(size.width * 0.14f, size.height * 0.77f, size.width * 0.31f, size.height * 0.69f, size.width * 0.5f, size.height * 0.69f)
                                    cubicTo(size.width * 0.69f, size.height * 0.69f, size.width * 0.86f, size.height * 0.77f, size.width * 0.88f, size.height)
                                    close()
                                }
                                drawPath(shoulders, Color(0xFFF5F5F5))
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0xFF303034))
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Edit Photo",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = RemindoFonts.Fredoka
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Name",
                        color = Color(0xFFE0E0E3),
                        fontSize = 15.sp,
                        fontFamily = RemindoFonts.Fredoka,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White,
                            fontFamily = RemindoFonts.Fredoka
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF111113),
                            unfocusedContainerColor = Color(0xFF111113),
                            focusedBorderColor = SettingsLine,
                            unfocusedBorderColor = SettingsLine,
                            cursorColor = SettingsTan
                        )
                    )

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Email",
                        color = Color(0xFFE0E0E3),
                        fontSize = 15.sp,
                        fontFamily = RemindoFonts.Fredoka,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White,
                            fontFamily = RemindoFonts.Fredoka
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF111113),
                            unfocusedContainerColor = Color(0xFF111113),
                            focusedBorderColor = SettingsLine,
                            unfocusedBorderColor = SettingsLine,
                            cursorColor = SettingsTan
                        )
                    )

                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = {
                            viewModel.updateName(editName)
                            viewModel.updateEmail(editEmail)
                            viewModel.saveProfile()
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SettingsTan,
                            contentColor = SettingsBrown,
                            disabledContainerColor = SettingsTan.copy(alpha = 0.65f),
                            disabledContentColor = SettingsBrown
                        )
                    ) {
                        Text(
                            text = if (state.isSaving) "Saving..." else "Save Changes",
                            fontSize = 17.sp,
                            fontFamily = RemindoFonts.Fredoka
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 38.sp,
                fontFamily = RemindoFonts.Sniglet,
                modifier = Modifier.padding(top = 10.dp, bottom = 48.dp)
            )

            Box(
                modifier = Modifier
                    .size(132.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD0D2D5)),
                contentAlignment = Alignment.Center
            ) {
                if (profileBitmap != null) {
                    Image(
                        bitmap = profileBitmap!!.asImageBitmap(),
                        contentDescription = "Profile image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Canvas(Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0xFFF5F5F5),
                            radius = 23.5.dp.toPx(),
                            center = Offset(size.width * 0.5f, size.height * 0.36f)
                        )
                        val shoulders = Path().apply {
                            moveTo(size.width * 0.12f, size.height)
                            cubicTo(size.width * 0.14f, size.height * 0.77f, size.width * 0.31f, size.height * 0.69f, size.width * 0.5f, size.height * 0.69f)
                            cubicTo(size.width * 0.69f, size.height * 0.69f, size.width * 0.86f, size.height * 0.77f, size.width * 0.88f, size.height)
                            close()
                        }
                        drawPath(shoulders, Color(0xFFF5F5F5))
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = profile?.name?.takeIf { it.isNotBlank() } ?: "Your Name",
                    color = Color.White,
                    fontSize = 27.sp,
                    lineHeight = 34.sp,
                    fontFamily = RemindoFonts.Fredoka
                )
                IconButton(onClick = { editName = profile?.name.orEmpty(); editEmail = profile?.email.orEmpty(); selectedPhotoUri = null; showEditProfile = true }, modifier = Modifier.size(42.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit profile",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
            Text(
                text = profile?.email?.takeIf { it.isNotBlank() } ?: "Add your email address",
                color = SettingsMuted,
                fontSize = 18.sp,
                lineHeight = 25.sp,
                fontFamily = RemindoFonts.Fredoka,
                modifier = Modifier.padding(top = 12.dp, bottom = 36.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(SettingsPanel)
                    .border(1.dp, SettingsLine, RoundedCornerShape(30.dp))
            ) {
                SettingsMenuRow("Voice", Icons.Outlined.Mic) {
                    Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                }
                SettingsMenuDivider()
                SettingsMenuRow("Unique Code", Icons.Outlined.Key) {
                    onOpenPage("unique-code")
                }
                SettingsMenuDivider()
                SettingsMenuRow("FAQ", Icons.Outlined.HelpOutline) { onOpenPage("faq") }
                SettingsMenuDivider()
                SettingsMenuRow(label = "Permissions", icon = Icons.Outlined.VerifiedUser, onClick = onOpenPermissions)
                SettingsMenuDivider()
                SettingsMenuRow("Feature Request & Issues", Icons.Outlined.AddComment) {
                    onOpenPage("feature-issue")
                }
                SettingsMenuDivider()
                SettingsMenuRow("Privacy Policy", Icons.Outlined.Lock) { onOpenPage("privacy") }
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun SettingsMenuRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFE0E0E3),
            modifier = Modifier.size(30.dp)
        )
        Text(
            text = label,
            color = Color(0xFFF2F2F3),
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontFamily = RemindoFonts.Sniglet,
            modifier = Modifier.padding(start = 18.dp)
        )
    }
}

@Composable
private fun SettingsMenuDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(SettingsLine))
}
