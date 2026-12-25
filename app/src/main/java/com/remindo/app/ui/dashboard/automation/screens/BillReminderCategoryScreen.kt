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
        animationSpec = tween(720),
        label = "cardFlip"
    )
    val frontVisible = rotation < 90f
    Box(
        Modifier.fillMaxWidth().height(226.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 10f * density
                shadowElevation = 20.dp.toPx()
                shape = RoundedCornerShape(23.dp)
                clip = true
            }
            .clip(RoundedCornerShape(23.dp))
            .background(Brush.linearGradient(
                listOf(Color(0xFFFFF0C7), Color(0xFF9C8A68), Color(0xFFE6D7B7), Color(0xFF5C5142))
            ))
            .padding(1.5.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { isBack = !isBack }
    ) {
        if (frontVisible) CreditCardFront(cardholderName)
        else CreditCardBack(Modifier.graphicsLayer { rotationY = 180f })
        // Fine reflective edge and soft moving-looking specular bands.
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(
                Color.White.copy(alpha = 0.17f), Color.Transparent,
                Color.White.copy(alpha = 0.045f), Color.Transparent
            ))
        ))
    }
    Text(if (isBack) "Tap the card to see the front" else "Tap the card to turn it over",
        color = CategoryInk.copy(alpha = 0.72f), fontFamily = RemindoFonts.ComicNeue,
        fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, top = 5.dp))
    Text("Illustrative Remindo card. Chip and number are decorative—not bank credentials.",
        color = CategoryInk.copy(alpha = 0.75f), fontFamily = RemindoFonts.ComicNeue, fontSize = 11.sp)
}

@Composable
private fun CreditCardFront(cardholderName: String) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF080E1B), Color(0xFF182A46),
                Color(0xFF34445B), Color(0xFF101827), Color(0xFF070B14)))
        ).padding(horizontal = 19.dp, vertical = 16.dp)
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.Top) {
                Column {
                    Text("REMiNDO", color = Color.White, fontFamily = RemindoFonts.Fredoka,
                        fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                    Text("PRIVATE • PREMIUM", color = Color(0xFFB9C8DC), fontSize = 7.sp, letterSpacing = 2.sp)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {\n                    Text("CONTACTLESS", color = Color(0xFFB9C8DC), fontSize = 6.sp, letterSpacing = 1.sp)\n                    Text("DEMO", color = Color(0xFFE4D3A2), fontSize = 8.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)\n                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetallicChip()
                Spacer(Modifier.width(14.dp))
                Text("5264  ••••  ••••  2048", color = Color(0xFFF0F3F8),
                    fontSize = 16.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Medium)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("CARDHOLDER", color = Color(0xFF9EADC2), fontSize = 7.sp, letterSpacing = 1.6.sp)
                    Text(cardholderName.uppercase(Locale.getDefault()), color = Color.White,
                        fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("PLATINUM", color = Color(0xFFE4D3A2), fontSize = 9.sp,
                        letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text("REMiNDO", color = Color.White, fontFamily = RemindoFonts.Fredoka,
                        fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        // A restrained diagonal specular highlight gives the dark metallic face a reflective finish.
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.13f),
                        Color.Transparent,
                        Color.White.copy(alpha = 0.035f),
                        Color.Transparent
                    )
                )
            )
        )
    }
}

@Composable
private fun MetallicChip() {
    Box(
        Modifier.size(width = 47.dp, height = 37.dp).clip(RoundedCornerShape(7.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFFF7D9), Color(0xFFB99B5B),
                Color(0xFFF7E8B8), Color(0xFF80683B), Color(0xFFEAD69D))))
            .padding(3.dp).clip(RoundedCornerShape(5.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFDCC58D), Color(0xFF9E824B))))
            .padding(1.dp).background(Color(0xFF725B35)).padding(1.dp)
    ) {
        Column(Modifier.fillMaxSize().clip(RoundedCornerShape(3.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFF0DDAA), Color(0xFFB69A60), Color(0xFFE8D19A))))
            .padding(2.dp), verticalArrangement = Arrangement.SpaceEvenly) {
            repeat(3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    repeat(3) {
                        Box(Modifier.weight(1f).height(8.dp).padding(horizontal = 1.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFFF0C2), Color(0xFF8D7446), Color(0xFFDCC58F)))))
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditCardBack(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(
        Brush.linearGradient(listOf(Color(0xFF080D17), Color(0xFF1B2B43), Color(0xFF090E19)))
    )) {
        Column(Modifier.fillMaxSize().padding(vertical = 16.dp)) {
            Box(Modifier.fillMaxWidth().height(43.dp).background(
                Brush.verticalGradient(listOf(Color(0xFF05070C), Color(0xFF252B34), Color(0xFF05070C)))
            ))
            Spacer(Modifier.height(13.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(3.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFF3F0E8), Color(0xFFD5D1C8), Color(0xFFF3F0E8)))))
                Spacer(Modifier.width(9.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("CVV", color = Color(0xFFAAB8CB), fontSize = 7.sp, letterSpacing = 1.sp)
                    Box(Modifier.width(43.dp).height(27.dp).clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFF4F1E9)), contentAlignment = Alignment.Center) {
                        Text("•••", color = Color(0xFF202733), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
            }
            Spacer(Modifier.height(7.dp))
            Text("SIGNATURE / AUTHORIZED SIGNATURE", modifier = Modifier.padding(start = 18.dp),
                color = Color(0xFF8796AA), fontSize = 6.sp, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("REMiNDO", color = Color.White, fontFamily = RemindoFonts.Fredoka,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("PLATINUM • ILLUSTRATIVE CARD", color = Color(0xFFAAB8CB),
                        fontSize = 7.sp, letterSpacing = 1.2.sp)
                }
                Text("NOT VALID FOR PAYMENT", color = Color(0xFFD5C49A),
                    fontSize = 7.sp, letterSpacing = 1.sp)
            }
        }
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
