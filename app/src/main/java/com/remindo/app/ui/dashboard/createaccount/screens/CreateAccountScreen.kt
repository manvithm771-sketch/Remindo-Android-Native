package com.remindo.app.features.profile.presentation

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.common.designsystem.theme.RemindoFonts

/** Request contract retained for navigation compatibility; city is entered in the form. */
typealias CityLocationRequest = (
    onCityDetected: (String) -> Unit,
    onError: (String) -> Unit
) -> Unit

private val AccountNavy = Color(0xFF171D69)
private val AccountNavyLight = Color(0xFF242D83)
private val AccountInk = Color(0xFF11143F)
private val AccountRed = Color(0xFFF12F50)
private val AccountFieldBorder = Color(0xFFD9DAE2)
private val AccountWhite = Color(0xFFFFFEFF)

/** Native Compose recreation of the supplied Create Account reference screen. */
@Composable
fun AccountSetupScreen(
    viewModel: ProfileViewModel,
    isEditing: Boolean,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    showCancel: Boolean = true,
    onRequestCityLocation: CityLocationRequest? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isLoading = state.profile is RemindoUiState.Loading
    val formEnabled = !state.isSaving && !isLoading
    val normalizedName = state.name.trim()
    val validName = normalizedName.length in 4..15 && normalizedName.all(Char::isLetter)
    val validPhone = state.phoneNumber.length == 10 &&
        state.phoneNumber.all(Char::isDigit) &&
        state.phoneNumber.firstOrNull() in listOf('6', '7', '8', '9')

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ProfileFeatureEvent.ProfileSaved -> {
                    Log.i("RemindoOnboarding", "PROFILE_SAVED_EVENT_RECEIVED")
                    com.remindo.app.app.navigation.OnboardingNavigationTrace.record("PROFILE saved event received")
                    onSaved()
                }
                is ProfileFeatureEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AccountWhite)
    ) {
        // The reference has a full-width navy banner with only its lower corners rounded.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(207.dp)
                .shadow(7.dp, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF171D65), Color(0xFF202A7B), Color(0xFF171D65))
                    )
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stripeWidth = 68.dp.toPx()
                var startX = -size.height
                while (startX < size.width + size.height) {
                    drawLine(
                        color = Color(0xFF080F48).copy(alpha = 0.20f),
                        start = Offset(startX, 0f),
                        end = Offset(startX + size.height, size.height),
                        strokeWidth = stripeWidth
                    )
                    startX += size.width * 0.34f
                }
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFF03030A))) { append("REMIND") }
                    withStyle(SpanStyle(color = AccountRed)) { append("O") }
                },
                fontSize = 51.sp,
                fontFamily = RemindoFonts.Sniglet,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-2.5).sp,
                modifier = Modifier.padding(bottom = 22.dp)
            )
        }

        // Decorative navy footer is intentionally separate from the scrollable form.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF171D65), Color(0xFF202A7B), Color(0xFF171D65))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 14.dp, top = 234.dp, bottom = 66.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isEditing) "Edit Account" else "Create An Account",
                color = AccountInk,
                fontSize = 24.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = RemindoFonts.Fredoka
            )

            Spacer(Modifier.height(26.dp))

            AccountInputField(
                value = state.name,
                onValueChange = { value ->
                    val lettersOnly = value.filter(Char::isLetter).take(15)
                    val formatted = lettersOnly.lowercase().replaceFirstChar { it.uppercase() }
                    viewModel.updateName(formatted)
                },
                placeholder = "First Name",
                icon = { Icon(Icons.Filled.Person, contentDescription = "First Name", tint = AccountNavy, modifier = Modifier.size(18.dp)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                enabled = formEnabled
            )
            Spacer(Modifier.height(22.dp))

            AccountInputField(
                value = state.phoneNumber,
                onValueChange = { value ->
                    val startsCorrectly = value.isEmpty() || value.firstOrNull() in listOf('6', '7', '8', '9')
                    if (value.length <= 10 && value.all(Char::isDigit) && startsCorrectly) {
                        viewModel.updatePhoneNumber(value)
                    }
                },
                placeholder = "Phone Number",
                icon = { Icon(Icons.Filled.Call, contentDescription = "Phone Number", tint = AccountNavy, modifier = Modifier.size(18.dp)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                enabled = formEnabled
            )
            Spacer(Modifier.height(20.dp))

            AccountInputField(
                value = state.email,
                onValueChange = viewModel::updateEmail,
                placeholder = "Email",
                icon = { Icon(Icons.Filled.Email, contentDescription = "Email", tint = AccountNavy, modifier = Modifier.size(18.dp)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                enabled = formEnabled
            )
            Spacer(Modifier.height(20.dp))

            AccountInputField(
                value = state.city,
                onValueChange = viewModel::updateCity,
                placeholder = "Your City",
                icon = { Icon(Icons.Filled.LocationOn, contentDescription = "Your City", tint = AccountNavy, modifier = Modifier.size(18.dp)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                enabled = formEnabled
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(50.dp)
                    .shadow(7.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF171D65), Color(0xFF202A7B), Color(0xFF171D65))
                        )
                    )
                    .clickable(enabled = formEnabled) {
                        when {
                            !validName -> Toast.makeText(context, "Name must contain 4–15 letters only.", Toast.LENGTH_SHORT).show()
                            !validPhone -> Toast.makeText(context, "Enter a 10-digit phone number starting with 6, 7, 8, or 9.", Toast.LENGTH_SHORT).show()
                            else -> viewModel.saveProfile()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        state.isSaving -> "Creating..."
                        isEditing -> "Save changes"
                        else -> "Create"
                    },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = RemindoFonts.Fredoka
                )
            }

            if (showCancel) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Cancel",
                    color = AccountNavy,
                    fontSize = 14.sp,
                    fontFamily = RemindoFonts.Fredoka,
                    modifier = Modifier.clickable(enabled = !state.isSaving, onClick = onBack).padding(8.dp)
                )
            }
        }
    }
}

@Composable
private fun AccountInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: @Composable () -> Unit,
    keyboardOptions: KeyboardOptions,
    enabled: Boolean
) {
    val shape = RoundedCornerShape(23.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .shadow(5.dp, shape)
            .clip(shape)
            .background(AccountWhite)
            .border(0.8.dp, AccountFieldBorder, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.padding(end = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.runtime.key(placeholder) { icon() }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            keyboardOptions = keyboardOptions,
            cursorBrush = SolidColor(AccountNavy),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = AccountInk,
                fontSize = 16.sp,
                fontFamily = RemindoFonts.Fredoka
            ),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = AccountInk,
                            fontSize = 17.sp,
                            fontFamily = RemindoFonts.Fredoka
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
