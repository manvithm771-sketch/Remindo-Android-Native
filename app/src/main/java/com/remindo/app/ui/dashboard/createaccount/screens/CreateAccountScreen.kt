package com.remindo.app.features.profile.presentation

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseAuth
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
import androidx.compose.ui.graphics.drawscope.Stroke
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
    onContinueWithGoogle: (() -> Unit)? = null,
    showCancel: Boolean = true,
    onRequestCityLocation: CityLocationRequest? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isLoading = state.profile is RemindoUiState.Loading
    val formEnabled = !state.isSaving && !isLoading
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Always inspect the returned intent. Google can return RESULT_CANCELED
        // together with an ApiException status; silently ignoring it hides the
        // actual reason the account selection did not complete.
        Log.i("RemindoGoogleSignIn", "ACCOUNT_PICKER_RESULT resultCode=${result.resultCode} dataPresent=${result.data != null}")
        try {
            val completedTask = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = completedTask.getResult(ApiException::class.java)
            Log.i("RemindoGoogleSignIn", "GOOGLE_ACCOUNT_RECEIVED emailPresent=${!account.email.isNullOrBlank()} idTokenPresent=${!account.idToken.isNullOrBlank()}")
            val idToken = account.idToken
            if (idToken.isNullOrBlank()) {
                Log.e("RemindoGoogleSignIn", "GOOGLE_ID_TOKEN_MISSING")
                Toast.makeText(context, "Google account selected, but no ID token was returned. Verify the Web OAuth client and Android SHA-1 in Firebase.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Google account received. Signing in…", Toast.LENGTH_SHORT).show()
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.i("RemindoGoogleSignIn", "FIREBASE_AUTH_SUCCESS")
                            val authenticatedEmail = task.result.user?.email ?: account.email
                            if (authenticatedEmail.isNullOrBlank()) {
                                Log.e("RemindoGoogleSignIn", "FIREBASE_EMAIL_MISSING")
                                Toast.makeText(context, "Google authentication succeeded, but no email was returned.", Toast.LENGTH_LONG).show()
                            } else {
                                viewModel.saveProfileWithGoogleEmail(authenticatedEmail)
                            }
                        } else {
                            Log.e("RemindoGoogleSignIn", "FIREBASE_AUTH_FAILED", task.exception)
                            Toast.makeText(context, "Firebase sign-in failed: ${task.exception?.localizedMessage ?: "unknown error"}", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        } catch (error: ApiException) {
            Log.e("RemindoGoogleSignIn", "GOOGLE_ACCOUNT_PICKER_FAILED statusCode=${error.statusCode}", error)
            Toast.makeText(context, "Google sign-in did not complete. Error code: ${error.statusCode}. Please share this code.", Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            Log.e("RemindoGoogleSignIn", "GOOGLE_SIGN_IN_UNEXPECTED_FAILURE", error)
            Toast.makeText(context, "Google sign-in error: ${error.localizedMessage ?: error.javaClass.simpleName}", Toast.LENGTH_LONG).show()
        }
    }
    val webClientIdResourceId = remember(context) {
        context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    }
    val googleSignInClient = remember(context, webClientIdResourceId) {
        if (webClientIdResourceId == 0) {
            null
        } else {
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(webClientIdResourceId))
                .requestEmail()
                .build()
            GoogleSignIn.getClient(context, options)
        }
    }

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
                fontFamily = RemindoFonts.App,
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
                value = state.city,
                onValueChange = viewModel::updateCity,
                placeholder = "Your City",
                icon = { Icon(Icons.Filled.LocationOn, contentDescription = "Your City", tint = AccountNavy, modifier = Modifier.size(18.dp)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                enabled = formEnabled
            )

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(58.dp)
                    .shadow(7.dp, CircleShape)
                    .clip(CircleShape)
                    .background(AccountWhite)
                    .border(0.8.dp, Color(0xFFF0F0F3), CircleShape)
                    .clickable(enabled = formEnabled) {
                        when {
                            state.name.isBlank() -> Toast.makeText(context, "Enter your name first.", Toast.LENGTH_SHORT).show()
                            !state.phoneNumber.matches(Regex("^[0-9]{10}$")) -> Toast.makeText(context, "Enter a valid 10-digit phone number.", Toast.LENGTH_SHORT).show()
                            state.city.isBlank() -> Toast.makeText(context, "Enter your city first.", Toast.LENGTH_SHORT).show()
                            onContinueWithGoogle != null -> onContinueWithGoogle()
                            else -> {
                                if (googleSignInClient == null) {
                                    Toast.makeText(context, "Firebase Google configuration is missing. Replace google-services.json with the file containing a Web OAuth client ID.", Toast.LENGTH_LONG).show()
                                } else {
                                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                                }
                            }
                        }
                    }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                GoogleMark(modifier = Modifier.size(28.dp))
                Spacer(Modifier.size(12.dp))
                Text(
                    text = "Continue with Google",
                    color = AccountNavy,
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
private fun GoogleMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.19f)
        val inset = size.minDimension * 0.12f
        val diameter = size.minDimension - inset * 2
        val topLeft = Offset(inset, inset)
        val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)
        drawArc(Color(0xFF4285F4), -45f, 105f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFF34A853), 60f, 95f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFFFBBC05), 155f, 105f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFFEA4335), 260f, 55f, false, topLeft, arcSize, style = stroke)
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width * 0.94f, size.height * 0.5f),
            strokeWidth = stroke.width,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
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
