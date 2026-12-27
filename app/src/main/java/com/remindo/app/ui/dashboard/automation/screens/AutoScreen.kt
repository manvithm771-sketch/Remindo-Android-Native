package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import java.util.Locale

private val AutoBg = Color(0xFFFADFB6)
private val AutoInk = Color(0xFF302216)

@Composable
fun AutoScreen(
    viewModel: AutomationViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (AutomationItem) -> Unit,
    onOpenCategory: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entries = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category in setOf("credit_card", "bill", "emi") }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute }).orEmpty()

    Column(
        Modifier.fillMaxSize().background(AutoBg).padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            androidx.compose.material3.IconButton(onClick = onBack) {
                Text("←", color = AutoInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text(
                "Bill Reminder",
                Modifier.weight(1f),
                color = AutoInk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Fredoka
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { CreditCardCategoryCard(onClick = { onOpenCategory("credit_card") }) }
            item { BillCategoryCard(onClick = { onOpenCategory("bill") }) }
            item { EmiCategoryCard(onClick = { onOpenCategory("emi") }) }

            when (val result = state.automations) {
                RemindoUiState.Loading -> item {
                    Text("Loading bill reminders…", color = AutoInk)
                }
                is RemindoUiState.Error -> item {
                    Text(result.message, color = AutoInk)
                }
                is RemindoUiState.Success -> {
                    if (entries.isNotEmpty()) {
                        item {
                            Text(
                                "Scheduled reminders",
                                color = AutoInk,
                                fontFamily = RemindoFonts.Fredoka,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        itemsIndexed(entries, key = { _, item -> item.id }) { index, item ->
                            BrushStrokeRow(
                                index = index,
                                title = item.title,
                                subtitle = "${item.subtitle.ifBlank { "Repeats every day" }}\n${String.format(Locale.getDefault(), "%02d:%02d", item.hour, item.minute)} · ${if (item.enabled) "Active" else "Paused"}",
                                showSerialNumber = false,
                                onClick = { onEdit(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditCardCategoryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(190.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF101B38), Color(0xFF243D70), Color(0xFF111827))
                    )
                )
                .padding(18.dp)
        ) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "CREDIT CARD",
                        color = Color.White,
                        fontFamily = RemindoFonts.Fredoka,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    Text("PLATINUM", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontFamily = RemindoFonts.Sniglet)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(width = 42.dp, height = 30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFE6D7A6), Color(0xFF9E8955))))
                    ) {
                        Column(Modifier.fillMaxSize().padding(5.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF78643B)))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF78643B)))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF78643B)))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("••••  ••••  ••••  0000", color = Color.White, fontSize = 16.sp, letterSpacing = 1.sp)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("CARDHOLDER", color = Color.White.copy(alpha = 0.65f), fontSize = 8.sp)
                        Text("CARDHOLDER NAME", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(24.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE94B45)))
                        Box(Modifier.padding(start = 0.dp).size(24.dp).clip(RoundedCornerShape(50)).background(Color(0xFFF2B544).copy(alpha = 0.9f)))
                    }
                }
            }
        }
    }
    Text(
        "Credit Card",
        color = AutoInk,
        fontFamily = RemindoFonts.Fredoka,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
private fun BillCategoryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE9EBDD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().height(112.dp).clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(70.dp).clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFD3E5D1)),
                contentAlignment = Alignment.Center
            ) {
                Text("₹", color = Color(0xFF28684B), fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Bill", color = AutoInk, fontFamily = RemindoFonts.Fredoka, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("Electricity, water, internet, rent and other bills", color = AutoInk.copy(alpha = 0.75f), fontFamily = RemindoFonts.ComicNeue, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun EmiCategoryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE7E2F1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().height(112.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(70.dp).clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFD7CBEA)),
                contentAlignment = Alignment.Center
            ) {
                Text("EMI", color = Color(0xFF55417A), fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("EMI", color = AutoInk, fontFamily = RemindoFonts.Fredoka, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("Track loan instalments and monthly payment dates", color = AutoInk.copy(alpha = 0.75f), fontFamily = RemindoFonts.ComicNeue, fontSize = 12.sp)
            }
        }
    }
}
