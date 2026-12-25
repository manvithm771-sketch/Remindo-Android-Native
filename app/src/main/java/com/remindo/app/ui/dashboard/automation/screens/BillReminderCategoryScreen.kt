package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import com.remindo.app.features.profile.presentation.ProfileViewModel
import java.util.Locale

private val CategoryBg = Color(0xFFFADFB6)
private val CategoryInk = Color(0xFF302216)

@Composable
fun BillReminderCategoryScreen(
    viewModel: AutomationViewModel,
    category: String,
    profileViewModel: ProfileViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val cardholderName = (profileState.profile as? RemindoUiState.Success)?.data?.name
        ?.takeIf { it.isNotBlank() } ?: profileState.name.takeIf { it.isNotBlank() } ?: "CARDHOLDER"
    val title = when (category) { "credit_card" -> "Credit Card"; "bill" -> "Bill"; else -> "EMI" }
    val entries = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == category }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute }).orEmpty()

    Column(Modifier.fillMaxSize().background(CategoryBg).padding(horizontal = 18.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Text("←", color = CategoryInk, fontFamily = RemindoFonts.App, fontSize = 28.sp) }
            Text(title, modifier = Modifier.weight(1f), color = CategoryInk,
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
            if (category == "credit_card") item { RealisticCreditCard(cardholderName) }
            else item { CategoryHero(title, if (category == "bill") "Electricity, water, internet and other recurring bills." else "Loan instalments and monthly repayment dates.") }
            item {
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF23865C)),
                    shape = RoundedCornerShape(16.dp)) {
                    Text(if (category == "credit_card") "Add credit card reminder" else "Add " + title + " reminder",
                        fontFamily = RemindoFonts.Sniglet, fontSize = 15.sp)
                }
            }
            item { Text("Your " + title + " reminders", color = CategoryInk, fontFamily = RemindoFonts.Fredoka, fontSize = 19.sp, fontWeight = FontWeight.SemiBold) }
            when (val result = state.automations) {
                RemindoUiState.Loading -> item { Text("Loading reminders…", color = CategoryInk) }
                is RemindoUiState.Error -> item { Text(result.message, color = CategoryInk) }
                is RemindoUiState.Success -> if (entries.isEmpty()) item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.72f)), shape = RoundedCornerShape(18.dp)) {
                        Text("No " + title + " reminders yet.", modifier = Modifier.padding(20.dp), color = CategoryInk, fontFamily = RemindoFonts.Sniglet)
                    }
                } else itemsIndexed(entries, key = { _, item -> item.id }) { index, item ->
                    BrushStrokeRow(index = index, title = item.title,
                        subtitle = item.subtitle.ifBlank { "Payment due" } + "\n" +
                            String.format(Locale.getDefault(), "%02d:%02d", item.hour, item.minute) +
                            " · " + if (item.enabled) "Active" else "Paused",
                        showSerialNumber = false, onClick = { onEdit(item) })
                }
            }
        }
    }
}

@Composable
private fun RealisticCreditCard(cardholderName: String) {
    var isBack by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isBack) 180f else 0f,
        animationSpec = tween(durationMillis = 1050, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "premiumCard3DFlip"
    )
    val frontVisible = rotation < 90f
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth()
                .height(232.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 28f * density
                    shadowElevation = 30.dp.toPx()
                    shape = RoundedCornerShape(25.dp)
                    clip = true
                }
                .clip(RoundedCornerShape(25.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFFF8E7), Color(0xFFB7A477), Color(0xFFF8E9C7), Color(0xFF76613C), Color(0xFFEAD9B1))
                    )
                )
                .padding(1.6.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable { isBack = !isBack }
        ) {
            if (frontVisible) CreditCardFront(cardholderName)
            else CreditCardBack(Modifier.graphicsLayer { rotationY = 180f })

            // Layered lacquer reflections and a narrow specular edge.
            Box(Modifier.fillMaxSize().background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.19f),
                        Color.Transparent,
                        Color(0xFFB8D5F5).copy(alpha = 0.055f),
                        Color.White.copy(alpha = 0.10f),
                        Color.Transparent
                    )
                )
            ))
        }
        Text(
            if (isBack) "Tap the card to return to the front" else "Tap the card to reveal the reverse side",
            color = CategoryInk.copy(alpha = 0.78f),
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, top = 7.dp)
        )
        Text(
            "Illustrative Remindo card. All card details are decorative, not payment credentials.",
            color = CategoryInk.copy(alpha = 0.72f),
            fontFamily = RemindoFonts.ComicNeue,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun CreditCardFront(cardholderName: String) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF050914), Color(0xFF14243D), Color(0xFF30445E),
                    Color(0xFF17243A), Color(0xFF080D18)
                )
            )
        ).padding(horizontal = 20.dp, vertical = 17.dp)
    ) {
        // Subtle brushed-metal diagonal sheen.
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent,
                    Color(0xFF9AB4D5).copy(alpha = 0.07f), Color.Transparent)
            )
        ))
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.Top) {
                Column {
                    Text("REMiNDO", color = Color(0xFFF7F3E9), fontFamily = RemindoFonts.Fredoka,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Text("PRIVATE • PREMIUM", color = Color(0xFFB7C6D9),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 7.sp, letterSpacing = 1.8.sp)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(")))", color = Color(0xFFE6D7B2), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("CONTACTLESS", color = Color(0xFFB7C6D9),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 6.sp, letterSpacing = 1.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetallicChip()
                Spacer(Modifier.width(14.dp))
                Text("5264  ••••  ••••  2048", color = Color(0xFFF2F4F8),
                    fontFamily = RemindoFonts.Sniglet, fontSize = 15.sp,
                    letterSpacing = 1.0.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("CARDHOLDER", color = Color(0xFF9EADC2),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 7.sp, letterSpacing = 1.5.sp)
                    Text(cardholderName.uppercase(Locale.getDefault()), color = Color.White,
                        fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("PLATINUM", color = Color(0xFFE8D5A5),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 9.sp,
                        letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text("REMiNDO", color = Color.White, fontFamily = RemindoFonts.Fredoka,
                        fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MetallicChip() {
    Box(
        Modifier.size(width = 48.dp, height = 39.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Brush.linearGradient(
                listOf(Color(0xFFFFF8DE), Color(0xFFB18C4B), Color(0xFFFFE8A9),
                    Color(0xFF80643A), Color(0xFFF4D99B))
            ))
            .padding(2.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFE8D19A), Color(0xFF8F7040), Color(0xFFDCC18A))))
            .padding(1.5.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF6F5733))
            .padding(1.dp)
            .background(Brush.linearGradient(listOf(Color(0xFFF3E0AD), Color(0xFFB18E52), Color(0xFFE8D19A))))
            .padding(2.dp)
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
            repeat(3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    repeat(3) { index ->
                        Box(
                            Modifier.weight(1f).height(8.dp).padding(horizontal = 1.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFFFF4CE), Color(0xFF9A7845), Color(0xFFE8D29C))
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditCardBack(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().background(
            Brush.linearGradient(
                listOf(Color(0xFF070B14), Color(0xFF1C2B41), Color(0xFF101A2A), Color(0xFF060A12))
            )
        )
    ) {
        Column(Modifier.fillMaxSize().padding(vertical = 15.dp)) {
            // Magnetic stripe with a subtle graphite edge.
            Box(
                Modifier.fillMaxWidth().height(46.dp).background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF03050A), Color(0xFF252B34), Color(0xFF090C12), Color(0xFF020408))
                    )
                )
            )
            Spacer(Modifier.height(15.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFF8F5ED), Color(0xFFD0CCC3), Color(0xFFF1EEE6))
                            )
                        ),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text("////  ////  ////", color = Color(0xFF8C8982),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 8.sp,
                        modifier = Modifier.padding(end = 8.dp))
                }
                Spacer(Modifier.width(9.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("CVV", color = Color(0xFFB6C2D2),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 7.sp, letterSpacing = 1.sp)
                    Box(
                        Modifier.width(43.dp).height(28.dp).clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFFF4F1E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("•••", color = Color(0xFF202733), fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
            }
            Text("SIGNATURE / AUTHORIZED SIGNATURE",
                modifier = Modifier.padding(start = 18.dp, top = 7.dp),
                color = Color(0xFF98A8BC), fontFamily = RemindoFonts.Sniglet,
                fontSize = 6.sp, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(Modifier.weight(1f)) {
                    Text("REMiNDO", color = Color.White, fontFamily = RemindoFonts.Fredoka,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("PLATINUM • ILLUSTRATIVE CARD", color = Color(0xFFB5C2D2),
                        fontFamily = RemindoFonts.Sniglet, fontSize = 7.sp, letterSpacing = 1.sp)
                }
                Text("NOT VALID FOR PAYMENT", color = Color(0xFFE2D1A7),
                    fontFamily = RemindoFonts.Sniglet, fontSize = 7.sp, letterSpacing = 0.7.sp)
            }
        }
        // Holographic-style reflective patch on the reverse.
        Box(
            Modifier.align(Alignment.CenterEnd).padding(end = 18.dp, top = 13.dp)
                .size(width = 24.dp, height = 19.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF7EA9C8), Color(0xFFB8A6D7), Color(0xFFD6C58F), Color(0xFF78A99B))
                    )
                )
        )
    }
}

@Composable
private fun CategoryHero(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (title == "Bill") Color(0xFFE9EBDD) else Color(0xFFE7E2F1))) {
        Row(Modifier.fillMaxWidth().height(132.dp).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(76.dp).clip(RoundedCornerShape(20.dp))
                .background(if (title == "Bill") Color(0xFFD3E5D1) else Color(0xFFD7CBEA)), contentAlignment = Alignment.Center) {
                Text(if (title == "Bill") "₹" else "EMI",
                    color = if (title == "Bill") Color(0xFF28684B) else Color(0xFF55417A),
                    fontSize = if (title == "Bill") 42.sp else 22.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = CategoryInk, fontFamily = RemindoFonts.Fredoka, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = CategoryInk.copy(alpha = 0.76f), fontFamily = RemindoFonts.ComicNeue, fontSize = 13.sp)
            }
        }
    }
}
