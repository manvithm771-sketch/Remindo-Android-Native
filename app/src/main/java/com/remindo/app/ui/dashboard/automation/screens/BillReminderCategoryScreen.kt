package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import java.util.Locale

private val CategoryBg = Color(0xFFFADFB6)
private val CategoryInk = Color(0xFF302216)

@Composable
fun BillReminderCategoryScreen(
    viewModel: AutomationViewModel,
    category: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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
            if (category == "credit_card") item { RealisticCreditCard() }
            else item { CategoryHero(title, if (category == "bill") "Electricity, water, internet and other recurring bills." else "Loan instalments and monthly repayment dates.") }
            item {
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF23865C)),
                    shape = RoundedCornerShape(16.dp)) {
                    Text(if (category == "credit_card") "Add credit card reminder" else "Add $title reminder",
                        fontFamily = RemindoFonts.Sniglet, fontSize = 15.sp)
                }
            }
            item { Text("Your $title reminders", color = CategoryInk, fontFamily = RemindoFonts.Fredoka, fontSize = 19.sp, fontWeight = FontWeight.SemiBold) }
            when (val result = state.automations) {
                RemindoUiState.Loading -> item { Text("Loading reminders…", color = CategoryInk) }
                is RemindoUiState.Error -> item { Text(result.message, color = CategoryInk) }
                is RemindoUiState.Success -> if (entries.isEmpty()) item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.72f)), shape = RoundedCornerShape(18.dp)) {
                        Text("No $title reminders yet.", modifier = Modifier.padding(20.dp), color = CategoryInk, fontFamily = RemindoFonts.Sniglet)
                    }
                } else itemsIndexed(entries, key = { _, item -> item.id }) { index, item ->
                    BrushStrokeRow(index = index, title = item.title,
                        subtitle = "${item.subtitle.ifBlank { "Payment due" }}\n${String.format(Locale.getDefault(), "%02d:%02d", item.hour, item.minute)} · ${if (item.enabled) "Active" else "Paused"}",
                        showSerialNumber = false, onClick = { onEdit(item) })
                }
            }
        }
    }
}

@Composable
private fun RealisticCreditCard() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
        Box(Modifier.fillMaxWidth().height(218.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF0A142B), Color(0xFF1E3154), Color(0xFF080D18))))
            .padding(20.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("REMiNDO", color = Color.White, fontFamily = RemindoFonts.Fredoka, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("SIGNATURE", color = Color(0xFFB8C7DF), fontSize = 8.sp, letterSpacing = 2.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("DEMO CARD", color = Color(0xFFC6D1E2), fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(width = 45.dp, height = 34.dp).clip(RoundedCornerShape(7.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFF3E4B7), Color(0xFF9B8755))))) {
                        Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                            repeat(3) { Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF75633D))) }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Text("••••  ••••  ••••  0000", color = Color.White, fontSize = 17.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Medium)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("CARDHOLDER", color = Color(0xFFAAB8CD), fontSize = 8.sp, letterSpacing = 1.sp)
                        Text("YOUR NAME", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(27.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE85B50)))
                        Box(Modifier.size(27.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE8B84F).copy(alpha = 0.94f)))
                    }
                }
            }
        }
    }
    Text("Visual demo only. Never enter a PIN, CVV, OTP or full card number in Remindo.",
        color = CategoryInk.copy(alpha = 0.75f), fontFamily = RemindoFonts.ComicNeue, fontSize = 12.sp)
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
