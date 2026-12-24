package com.remindo.app.ui.dashboard.settings.screens.unique_code

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val CodePanel = Color(0xFF1E1E20)
private val CodeBorder = Color(0xFF37373A)
private val CodeTan = Color(0xFFF4D9B0)
private val CodeMuted = Color(0xFFB5B5BA)

@Composable
fun UniqueCodeScreen(
    uniqueCode: String? = null,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf(uniqueCode) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun generateCode() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            statusMessage = "Sign in with your Remindo account before generating a code."
            return
        }
        if (isLoading) return

        isLoading = true
        statusMessage = null
        FirebaseFunctions.getInstance("asia-south1")
            .getHttpsCallable("generateUniqueCode")
            .call()
            .addOnSuccessListener { result ->
                val response = result.data as? Map<*, *>
                val generated = response?.get("code") as? String
                if (generated != null && Regex("^R[A-Z0-9]{6}$").matches(generated)) {
                    code = generated
                    statusMessage = "Your code is ready. It is reserved for your account."
                } else {
                    statusMessage = "The server returned an invalid code. Please try again."
                }
                isLoading = false
            }
            .addOnFailureListener { error ->
                statusMessage = error.localizedMessage
                    ?: "Could not generate your code. Please try again."
                isLoading = false
            }
    }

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
                        text = code ?: "R • • • • • •",
                        color = Color.White,
                        fontSize = 30.sp,
                        letterSpacing = 3.sp,
                        fontFamily = RemindoFonts.Fredoka,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = if (code.isNullOrBlank()) {
                            "Generate your permanent code. It will be securely saved to your Remindo account."
                        } else {
                            "This code is reserved for your account. Share it only with the person you want to pair with."
                        },
                        color = CodeMuted,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontFamily = RemindoFonts.Sniglet,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = { generateCode() },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CodeTan,
                            contentColor = Color(0xFF242424)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color(0xFF242424),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (code == null) "Generate Unique Code" else "Load My Code",
                                fontFamily = RemindoFonts.Fredoka
                            )
                        }
                    }

                    statusMessage?.let { message ->
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = message,
                            color = CodeMuted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontFamily = RemindoFonts.Sniglet,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
